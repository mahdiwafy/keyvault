import test from "node:test"; import assert from "node:assert";
import WebSocket from "ws"; import { createRelay } from "./relay.mjs";
test("room-forward round trip", async () => {
  const srv = createRelay(); await new Promise(r => srv.listen(0,"127.0.0.1",r));
  const url = `ws://127.0.0.1:${srv.address().port}/v1/ws`;
  const room = "ab".repeat(32);
  const open = () => new Promise((res,rej)=>{
    const ws=new WebSocket(url); const queue=[]; const waiters=[];
    ws.on("message", d => waiters.length ? waiters.shift()(d) : queue.push(d));
    ws.next = () => queue.length ? Promise.resolve(queue.shift()) : new Promise(r=>waiters.push(r));
    ws.on("open",()=>res(ws)); ws.on("error",rej);
  });
  const a = await open(); const welcome = JSON.parse(await a.next());
  assert.equal(welcome.features[0],"room-forward");
  a.send(JSON.stringify({t:"join",room}));
  assert.deepEqual(JSON.parse(await a.next()).peers,[]);
  const b = await open(); await b.next();
  b.send(JSON.stringify({t:"join",room}));
  const joinedB = JSON.parse(await b.next()); assert.equal(joinedB.peers.length,1);
  const presence = JSON.parse(await a.next()); assert.equal(presence.state,"join");
  const frame = Buffer.concat([Buffer.from([3]),Buffer.from(room,"hex"),Buffer.from(presence.peer,"hex"),Buffer.from("hello")]);
  a.send(frame);
  const out = Buffer.from(await b.next());
  assert.equal(out.subarray(49).toString(),"hello");
  assert.equal(out.subarray(33,49).toString("hex"), welcome.peer);
  a.close(); b.close(); srv.close();
});
