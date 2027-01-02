# KeyVault relay (minimal)

Room-forward only relay for **Use phone** and web item transfer. No mailbox,
TURN, cable or native sync. Clients encrypt end to end; room ids derive from
a shared secret, so the relay only sees room/peer ids, sizes and timing.

```sh
npm install
RELAY_BIND=127.0.0.1:7400 npm start
curl -f http://127.0.0.1:7400/healthz
```

Deploy behind a TLS reverse proxy as `relay.keyvault.mahdiwafy.my.id`
(WebSocket upgrade on `/v1/ws`, idle timeout >= 120s), with a DNS record
pointing at the host. Without that DNS + deployment, Use phone cannot work:
the extension and phone both dial `wss://relay.keyvault.mahdiwafy.my.id/v1/ws`.
