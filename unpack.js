// Decodes the PNGs inside files.zip with the browser's native inflater, so the Java game receives
// ready-made pixels instead of decoding PNGs itself (slow when Java runs as WebAssembly).
//
// Output ("files.zip.pixels", big-endian, read by towerdefense.io.GameFiles):
//   "PIX1", u32 count, then per image: u16 name length, UTF-8 name (path inside the zip),
//   u8 BufferedImage type (5 = TYPE_3BYTE_BGR, 6 = TYPE_4BYTE_ABGR), u32 width, u32 height,
//   then width * height * channels bytes in that type's raster order (B,G,R or A,B,G,R).
// These are exactly the image types and rasters javax.imageio produces for 8-bit RGB / RGBA PNGs.
// PNGs of any other kind are left out and the game decodes them itself.

const TYPE_3BYTE_BGR = 5;
const TYPE_4BYTE_ABGR = 6;

/** Returns [name, bytes] for every stored (uncompressed) entry of a zip archive. */
export function zipEntries(zip) {
  const view = new DataView(zip.buffer, zip.byteOffset, zip.byteLength);
  let end = zip.length - 22;
  while (end >= 0 && view.getUint32(end, true) !== 0x06054b50) end--;
  if (end < 0) throw new Error("files.zip: no central directory");
  const count = view.getUint16(end + 10, true);
  let at = view.getUint32(end + 16, true);
  const entries = [];
  const utf8 = new TextDecoder();
  for (let i = 0; i < count; i++) {
    if (view.getUint32(at, true) !== 0x02014b50) throw new Error("files.zip: bad central directory");
    const method = view.getUint16(at + 10, true);
    const size = view.getUint32(at + 20, true);
    const nameLength = view.getUint16(at + 28, true);
    const extraLength = view.getUint16(at + 30, true);
    const commentLength = view.getUint16(at + 32, true);
    const local = view.getUint32(at + 42, true);
    const name = utf8.decode(zip.subarray(at + 46, at + 46 + nameLength));
    at += 46 + nameLength + extraLength + commentLength;
    if (name.endsWith("/")) continue;
    if (method !== 0) throw new Error("files.zip: " + name + " is compressed");
    const start = local + 30 + view.getUint16(local + 26, true) + view.getUint16(local + 28, true);
    entries.push([name, zip.subarray(start, start + size)]);
  }
  return entries;
}

async function inflate(parts) {
  const stream = new Blob(parts).stream().pipeThrough(new DecompressionStream("deflate"));
  return new Uint8Array(await new Response(stream).arrayBuffer());
}

/** Decodes an 8-bit, non-interlaced RGB or RGBA PNG; returns null for any other kind. */
export async function decodePng(png) {
  const view = new DataView(png.buffer, png.byteOffset, png.byteLength);
  if (view.getUint32(0) !== 0x89504e47 || view.getUint32(4) !== 0x0d0a1a0a) return null;
  let width = 0, height = 0, depth = 0, colour = 0, interlace = 0;
  const idat = [];
  for (let at = 8; at + 8 <= png.length;) {
    const length = view.getUint32(at);
    const type = view.getUint32(at + 4);
    if (type === 0x49484452) { // IHDR
      width = view.getUint32(at + 8);
      height = view.getUint32(at + 12);
      depth = png[at + 16];
      colour = png[at + 17];
      interlace = png[at + 20];
    } else if (type === 0x49444154) { // IDAT
      idat.push(png.subarray(at + 8, at + 8 + length));
    } else if (type === 0x49454e44) { // IEND
      break;
    } else if (!(png[at + 4] & 0x20)) {
      return null; // an unknown critical chunk: leave this file to Java
    }
    at += 12 + length;
  }
  if (depth !== 8 || interlace !== 0 || (colour !== 2 && colour !== 6) || width === 0 || height === 0) return null;
  const channels = colour === 6 ? 4 : 3;
  const stride = width * channels;
  const data = await inflate(idat);
  if (data.length < height * (stride + 1)) throw new Error("PNG data too short");
  const pixels = new Uint8Array(width * height * channels);
  let previous = new Uint8Array(stride);
  let row = new Uint8Array(stride);
  for (let y = 0; y < height; y++) {
    const line = y * (stride + 1);
    const filter = data[line];
    for (let i = 0; i < stride; i++) {
      const raw = data[line + 1 + i];
      const left = i >= channels ? row[i - channels] : 0;
      const up = previous[i];
      let value;
      switch (filter) {
        case 0: value = raw; break;
        case 1: value = raw + left; break;
        case 2: value = raw + up; break;
        case 3: value = raw + ((left + up) >> 1); break;
        case 4: {
          const corner = i >= channels ? previous[i - channels] : 0;
          const p = left + up - corner;
          const pa = Math.abs(p - left), pb = Math.abs(p - up), pc = Math.abs(p - corner);
          value = raw + (pa <= pb && pa <= pc ? left : pb <= pc ? up : corner);
          break;
        }
        default: throw new Error("PNG filter " + filter);
      }
      row[i] = value & 0xff;
    }
    // RGB(A) to the Java raster order: B,G,R or A,B,G,R.
    const out = y * stride;
    if (channels === 4) {
      for (let i = 0; i < stride; i += 4) {
        pixels[out + i] = row[i + 3];
        pixels[out + i + 1] = row[i + 2];
        pixels[out + i + 2] = row[i + 1];
        pixels[out + i + 3] = row[i];
      }
    } else {
      for (let i = 0; i < stride; i += 3) {
        pixels[out + i] = row[i + 2];
        pixels[out + i + 1] = row[i + 1];
        pixels[out + i + 2] = row[i];
      }
    }
    [previous, row] = [row, previous];
  }
  return { width, height, type: channels === 4 ? TYPE_4BYTE_ABGR : TYPE_3BYTE_BGR, pixels };
}

/** Decodes every PNG in the zip and packs the results in the format described above. */
export async function packPixels(zip) {
  const entries = zipEntries(zip).filter(([name]) => name.endsWith(".png"));
  const images = (await Promise.all(entries.map(async ([name, bytes]) => [name, await decodePng(bytes)])))
    .filter(([, image]) => image !== null);
  const names = images.map(([name]) => new TextEncoder().encode(name));
  let size = 8;
  images.forEach(([, image], i) => { size += 2 + names[i].length + 1 + 8 + image.pixels.length; });
  const packed = new Uint8Array(size);
  const view = new DataView(packed.buffer);
  packed.set([0x50, 0x49, 0x58, 0x31]); // "PIX1"
  view.setUint32(4, images.length);
  let at = 8;
  images.forEach(([, image], i) => {
    view.setUint16(at, names[i].length);
    packed.set(names[i], at + 2);
    at += 2 + names[i].length;
    packed[at] = image.type;
    view.setUint32(at + 1, image.width);
    view.setUint32(at + 5, image.height);
    packed.set(image.pixels, at + 9);
    at += 9 + image.pixels.length;
  });
  return packed;
}
