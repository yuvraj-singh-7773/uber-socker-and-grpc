# Uber Socket and gRPC

A Spring Boot messaging service for the [Ride Booking System](https://github.com/yuvraj-singh-7773/ride-booking-system). It receives ride notifications over gRPC, forwards them to driver-specific STOMP topics, and relays driver acceptances back to the booking API.

## Architecture

```mermaid
sequenceDiagram
    participant API as Ride Booking API
    participant Socket as Uber Socket
    participant Driver as Driver Console
    API->>Socket: gRPC notifyDriversForNewRide
    Socket->>Driver: STOMP /topic/new-ride/{driverId}
    Driver->>Socket: STOMP /app/ride-acceptance
    Socket->>API: gRPC acceptRide
```

The socket service publishes a separate message to each driver ID supplied by the booking API. The console subscribes to the selected driver's topic.

## Requirements

- JDK 17 and the included Gradle wrapper
- The [Ride Booking System](https://github.com/yuvraj-singh-7773/ride-booking-system) for end-to-end booking and acceptance

## Run locally

From the project root, start the socket service.

```bash
./gradlew bootRun
```

Start the booking API using its README instructions, then open [http://localhost:8085](http://localhost:8085). In **Split Demo**, select an available driver with GPS near the pickup, request a ride, and accept it in **Incoming requests**.

Gradle generates the protobuf and gRPC Java classes from `src/main/proto/Ride.proto` during the build. Keep that contract aligned with the booking API's proto file when changing the RPC messages.

## Connections

| Setting | Default | Purpose |
| --- | --- | --- |
| `server.port` | `8082` | HTTP and SockJS endpoint |
| `grpc.server.port` | `9091` | Receives notifications from the booking API |
| `grpc.client.host` | `localhost` | Booking API host |
| `grpc.client.port` | `9090` | Booking API gRPC port |

These settings are in `src/main/resources/application.properties` and can be overridden with Spring configuration. The booking API's gRPC client must target this service's gRPC server port.

## Messaging destinations

| Destination | Direction | Purpose |
| --- | --- | --- |
| `/ws-uber` | Client connection | SockJS endpoint for STOMP |
| `/topic/new-ride/{driverId}` | Server to client | New ride notification |
| `/app/ride-acceptance` | Client to server | Accept a booking |

A ride notification contains `bookingId`, `pickUpLocationLatitude`, and `pickUpLocationLongitude`. An acceptance message has this shape.

```json
{"driverId": 1, "bookingId": 42}
```

## gRPC services

- `RideNotificationService.notifyDriversForNewRide` receives the booking ID, pickup coordinates, and driver IDs.
- `RideService.acceptRide` is called on the booking API to record an acceptance.

The service uses plaintext gRPC for local development. A reachable booking API is required for acceptance to complete.

## Project layout

```text
src/main/java/com/example/ubersocket/
  config/       WebSocket and gRPC server configuration
  controllers/  STOMP acceptance handler
  client/       Booking API gRPC client
  service/      Notification handling and publishing
  dtos/         Messaging payloads
src/main/proto/ Shared gRPC contract
```

## Build

```bash
./gradlew compileJava
./gradlew build
```

If startup reports that a port is already in use, check for another instance of either service.

## Deploy on Render

The Dockerfile builds the service with Java 17 and limits the JVM heap to
`-Xmx350m`. The `render.yaml` Blueprint enables the `render` profile
and checks `/health`.

Set `GRPC_CLIENT_HOST` and `GRPC_CLIENT_PORT` to the booking API's
reachable gRPC address. The default gRPC port is 9090. Configure the
booking API's `GRPC_CLIENT_HOST` and `GRPC_CLIENT_PORT` to reach
this service on port 9091.

The browser connects to the public HTTPS SockJS endpoint at
`/ws-uber`. Both services need private network access for gRPC.
Render free web services cannot receive private network traffic. Use paid
instances in the same workspace and region for this two-service setup.
Free web services also spin down after 15 minutes of inactivity.
