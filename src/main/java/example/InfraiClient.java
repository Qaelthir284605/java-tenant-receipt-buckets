package example;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Base64;

public class InfraiClient {
  private final HttpClient http = HttpClient.newHttpClient();
  private final String key;
  private final String base = "https://api.infrai.cc";

  public InfraiClient(String key) { this.key = key; }

  public String createBucket(String name) throws IOException, InterruptedException {
    return call("POST", "/v1/storage/bucket/create", "{\"name\":\"" + esc(name) + "\"}");
  }

  public String putObject(String bucket, String objectKey, String contentType, byte[] data)
      throws IOException, InterruptedException {
    String body = "{\"data_base64\":\"" + Base64.getEncoder().encodeToString(data)
        + "\",\"content_type\":\"" + esc(contentType) + "\"}";
    return call("PUT", "/v1/storage/object/put/" + esc(bucket) + "/" + esc(objectKey), body);
  }

  public String listObjects(String bucket) throws IOException, InterruptedException {
    return call("GET", "/v1/storage/object/list/" + esc(bucket), null);
  }

  private String call(String method, String path, String body) throws IOException, InterruptedException {
    HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + path))
        .header("Authorization", "Bearer " + key).header("Content-Type", "application/json");
    if (body == null) b.method(method, HttpRequest.BodyPublishers.noBody());
    else b.method(method, HttpRequest.BodyPublishers.ofString(body));
    HttpResponse<String> response = http.send(b.build(), HttpResponse.BodyHandlers.ofString());
    String env = response.body();
    if (!env.contains("\"ok\":true")) throw new IOException("Infrai request rejected: " + env);
    return env;
  }

  private static String esc(String value) { return value.replace("\\", "\\\\").replace("\"", "\\\""); }
}
