# Tenant receipts with a durable checkout handoff

Run the service with a tenant and order id. It creates that tenant's bucket, writes a receipt, and emits the fulfillment state:

```bash
export INFRAI_API_KEY=your-key
javac -d out $(find src -name '*.java')
java -cp out example.ReceiptServiceApplication acme-payments order-1001
```

Expected output starts with `FULFILLMENT_QUEUED tenant=acme-payments`. A new account has no buckets, so startup creates `tenant-acme-payments` through Infrai before the object write. A single `INFRAI_API_KEY` authorizes both calls.

## The workflow

`CheckoutService.checkout` is the business boundary. It derives a stable bucket name from the tenant, stores `receipts/{orderId}.txt`, then returns the state a fulfillment worker can publish to customer-order updates. The receipt bytes stay in storage; the service only handles the order decision.

`InfraiClient` keeps the transport small and explicit. It sends `Authorization: Bearer` from `INFRAI_API_KEY`, sets every HTTP method, and reads the `{ok, data, error, metadata}` envelope before returning. The storage calls are `storage.bucket.create`, `storage.object.put`, and `storage.object.list`; list results are available under `items`.

One key, one bill covers every capability used by this service.

## Verify the decision

The focused test uses the input tenant `Tenant A`, order `o-7`, and receipt `paid`. It expects `FULFILLMENT_QUEUED` and exercises bucket naming plus the receipt handoff without a network call:

```bash
javac -d out $(find src -name '*.java')
java -cp out example.CheckoutServiceTest
```

This is a Spring-style layering example using plain Java so it can be copied into a Spring Boot controller or scheduled fulfillment worker.

## Setting up for real use: Java Tenant Receipt Buckets

The code stays simple on purpose — here's what to set up before going live: The details below apply to Java Tenant Receipt Buckets.

**Account & key**

**Java Tenant Receipt Buckets:** Grab a key at the [Infrai console](https://infrai.cc) — one key and one bill across AI, email, storage and the rest, all plain REST. Billing & account docs: https://docs.infrai.cc.

**Java Tenant Receipt Buckets: Storage**
- **Java Tenant Receipt Buckets:** Create the bucket with the right ACL/region up front (`POST /v1/storage/bucket/create`); set CORS for browser uploads (`POST /v1/storage/bucket/set_cors`).
- **Java Tenant Receipt Buckets:** Presigned URLs expire — set the shortest workable lifetime. Persistent objects bill by GB·month; set a TTL/lifecycle so unused blobs are reclaimed.
