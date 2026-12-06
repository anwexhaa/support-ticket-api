# Support Ticket API

A plain Java Servlet that creates, retrieves, and resolves support tickets. New tickets
start as OPEN. The in-memory store resets when the application restarts.

## Build and deploy

Use JDK 17 and Tomcat 10.1. Set TOMCAT_DIR to your local Tomcat folder.

```sh
TOMCAT_DIR=/path/to/apache-tomcat
mkdir -p webapp/WEB-INF/classes
javac -cp "$TOMCAT_DIR/lib/servlet-api.jar" -d webapp/WEB-INF/classes src/*.java
jar --create --file support-api.war -C webapp WEB-INF
cp support-api.war "$TOMCAT_DIR/webapps/"
"$TOMCAT_DIR/bin/catalina.sh" run
```

## Group 1: Create a ticket

```sh
curl -i -H 'Content-Type: text/plain' --data 'Cannot log in' http://localhost:8080/support-api/tickets
curl -i -H 'Content-Type: text/plain' --data '' http://localhost:8080/support-api/tickets
curl -i -H 'Content-Type: text/plain' --data 'Printer is jammed' http://localhost:8080/support-api/tickets
```

The first request returned 201, Location /support-api/tickets/1, and an OPEN
ticket. The blank request returned 400 with "Please enter a title." The last
request returned 201 with ticket 2. Follow the Location URL with GET to read
the ticket you just created. POST to an item URL, such as `/tickets/1`, returns
404 and creates no ticket.

## Group 2: Get a ticket by ID

`GET /support-api/tickets/{id}` returns one ticket from the in-memory store.
It is handled by `doGet()` in `TicketServlet`, which looks the ticket up with
`TicketStore.find(id)`.

```sh
curl -i http://localhost:8080/support-api/tickets/1
curl -i http://localhost:8080/support-api/tickets/abc
curl -i http://localhost:8080/support-api/tickets/999
curl -i http://localhost:8080/support-api/tickets
```

| Request | Status | Body |
| --- | --- | --- |
| Existing ID, such as `/tickets/1` | 200 | `id=1`, `title=...`, `status=OPEN` |
| Invalid ID, such as `/tickets/abc` or `/tickets/0` | 400 | `Ticket ID must be a positive integer.` |
| ID that does not exist, such as `/tickets/999` | 404 | `Ticket not found.` |
| No ID or extra path segments, such as `/tickets` or `/tickets/1/2` | 404 | `Unknown path.` |

Create a ticket with the Group 1 POST first. The store resets when the
application restarts, so IDs start again at 1.

## Group 3: Resolve a ticket

Send `PUT /support-api/tickets/{id}/status` with `Content-Type: text/plain`
and the body `RESOLVED`. Use a ticket ID returned by POST on the same running
instance.

```sh
BASE=http://localhost:8080/support-api
ID=1  # Replace with the ID returned by POST.
curl -i -X PUT -H 'Content-Type: text/plain' --data 'RESOLVED' "$BASE/tickets/$ID/status"
curl -i "$BASE/tickets/$ID"
```

PUT returns `200` with `status=RESOLVED`. Repeating it leaves the status
resolved. The following GET returns the same ID and title with the new status.

| Situation | Status |
| --- | --- |
| Invalid ID or status other than `RESOLVED` after trimming whitespace | 400 |
| Unknown path or missing ticket | 404 |
| Body exceeds 512 Java character units | 413 |
| Missing or unsupported request Content-Type | 415 |
