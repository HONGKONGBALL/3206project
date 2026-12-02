// Exercise the shipped launcher with a recording CheerpJ adapter.
import {readFileSync} from "node:fs";
import assert from "node:assert/strict";
const html = readFileSync("web/index.html", "utf8");
const body = html.match(/<script type="module">([\s\S]*?)<\/script>/)[1];
const AsyncFunction = (async () => {}).constructor;
const launch = new AsyncFunction("location", "document", "cheerpjInit", "cheerpjCreateDisplay", "cheerpjRunJar", body);
const base = "/app/test/";
console.log("query\tjavaArgs");
for (const [query, seed] of [
  ["", null], ["?seed=", null], ["?seed=0", "0"], ["?seed=-5", "-5"], ["?seed=%2B0017", "17"],
  ["?seed=9223372036854775807", "9223372036854775807"], ["?seed=-9223372036854775808", "-9223372036854775808"],
  ...["9223372036854775808", "-9223372036854775809", "1.5", "1e2", "xyz", "%201", "9%0A"].map(value => ["?seed=" + value, null])
]) {
  let args;
  await launch({pathname: "/test/index.html", search: query}, {getElementById: () => ({addEventListener() {}})},
    async () => {}, () => {}, (...actual) => { args = actual; });
  assert.deepEqual(args, [base + "game.jar", base, ...(seed === null ? [] : ["--climb-seed", seed])]);
  console.log(query + "\t" + args.slice(1).join(" "));
}
