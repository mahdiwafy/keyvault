// Minimal room-forward relay for "Use phone" / web item transfer.
// No mailbox, TURN, cable or native sync: welcome/join/presence, binary
// 0x03|room|peer|payload forwarding, pub msg, ping/pong, /healthz.
// Frames are end-to-end encrypted by clients; room ids derive from a secret.
import { createServer } from "node:http";
import { randomBytes } from "node:crypto";
import { WebSocketServer } from "ws";

const MAX = 65536, HEADER = 49;
const rooms = new Map(); // room -> Map peer -> ws
const hex = (n) => randomBytes(n).toString("hex");
const isRoom = (s) => typeof s === "string" && /^[a-f0-9]{64}$/.test(s);
const send = (ws, obj) => ws.readyState === 1 && ws.send(JSON.stringify(obj));

export function createRelay() {
  const http = createServer((req, res) => {
    if (req.url === "/healthz") { res.writeHead(200, {"content-type":"text/plain"}); res.end("ok\n"); }
    else { res.writeHead(404); res.end(); }
  });
  const wss = new WebSocketServer({ server: http, path: "/v1/ws", maxPayload: MAX });
  wss.on("connection", (ws) => {
    const peer = hex(16);
    const joined = new Set();
    send(ws, { t:"welcome", v:1, peer, features:["room-forward"],
      limits:{ maxMessageBytes:MAX, messagesPerSecond:50, bytesPerSecond:2097152,
        roomsPerConnection:16, peersPerRoom:4, queuedFrames:128, idleSeconds:60 } });
    const leave = (room) => {
      const members = rooms.get(room); if (!members?.delete(peer)) return;
      joined.delete(room);
      for (const other of members.values()) send(other, {t:"presence", room, peer, state:"leave"});
      if (!members.size) rooms.delete(room);
    };
    ws.on("message", (data, isBinary) => {
      if (isBinary) {
        const frame = Buffer.from(data);
        if (frame.length <= HEADER || frame[0] !== 3) return ws.close(1008);
        const room = frame.subarray(1,33).toString("hex");
        const to = frame.subarray(33,49).toString("hex");
        if (!joined.has(room)) return send(ws,{t:"err",code:"not_joined",room});
        const target = rooms.get(room)?.get(to); if (!target) return;
        const out = Buffer.concat([frame.subarray(0,33), Buffer.from(peer,"hex"), frame.subarray(49)]);
        if (target.readyState === 1) target.send(out);
        return;
      }
      let frame; try { frame = JSON.parse(data.toString()); } catch { return ws.close(1008); }
      if (frame.t === "ping") return send(ws,{t:"pong"});
      if (frame.t === "join" && isRoom(frame.room)) {
        if (joined.size >= 16) return send(ws,{t:"err",code:"too_many_rooms",room:frame.room});
        let members = rooms.get(frame.room);
        if (!members) rooms.set(frame.room, members = new Map());
        if (!members.has(peer) && members.size >= 4) return send(ws,{t:"err",code:"room_full",room:frame.room});
        const peers = [...members.keys()].filter(p => p !== peer);
        members.set(peer, ws); joined.add(frame.room);
        send(ws,{t:"joined",room:frame.room,peers});
        for (const [p,other] of members) if (p !== peer) send(other,{t:"presence",room:frame.room,peer,state:"join"});
        return;
      }
      if (frame.t === "leave" && isRoom(frame.room)) return leave(frame.room);
      if (frame.t === "pub" && isRoom(frame.room) && typeof frame.data === "string") {
        if (!joined.has(frame.room)) return send(ws,{t:"err",code:"not_joined",room:frame.room});
        for (const [p,other] of rooms.get(frame.room) ?? [])
          if (p !== peer && (frame.to === "*" || frame.to === p))
            send(other,{t:"msg",room:frame.room,from:peer,data:frame.data});
        return;
      }
      send(ws,{t:"err",code:"unknown_type"});
    });
    ws.on("close", () => [...joined].forEach(leave));
  });
  return http;
}
if (import.meta.url === `file://${process.argv[1]}`) {
  const [host, port] = (process.env.RELAY_BIND ?? "127.0.0.1:7400").split(":");
  createRelay().listen(Number(port), host, () => console.log(`relay on ${host}:${port}`));
}
