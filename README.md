# Student Task Manager (DevOps ABA project)

A small REST API for tracking student tasks, built to demonstrate a DevOps workflow:
**Git/GitHub -> Maven -> Jenkins -> Docker -> Slack notification**.

## Endpoints
| Method | Path | Description |
|---|---|---|
| GET | /health | Health check |
| GET | /tasks | List all tasks |
| POST | /tasks | Create task, body `{"title":"..","subject":".."}` |
| GET | /tasks/{id} | Get one task |
| PUT | /tasks/{id}/done | Mark task done |
| DELETE | /tasks/{id} | Delete task |

## Run locally
```bash
mvn clean package            # compiles, runs unit tests, builds target/student-task-manager-1.0.0.jar
java -jar target/student-task-manager-1.0.0.jar
curl localhost:8080/health
```

## Run with Docker
```bash
docker build -t student-task-manager .
docker run -d -p 8080:8080 --name stm student-task-manager
curl localhost:8080/health
```

## Jenkins + Slack
1. Install the *Slack Notification* plugin and add a Slack token as a Jenkins credential.
2. Configure Maven (`Maven3`) and JDK (`JDK17`) under *Manage Jenkins > Tools*.
3. Create a Pipeline job pointing at this repo; Jenkins reads the `Jenkinsfile`.
4. Each build posts SUCCESS / FAILED to the `#devops-builds` Slack channel.

## Web frontend
Open http://localhost:8080/ after starting the app. The page is served by the same Java
application (`src/main/resources/static/index.html`) and uses the REST API above to add,
complete, filter and delete tasks.

## Slack notifications from the app
Set the `SLACK_WEBHOOK_URL` environment variable (a Slack Incoming Webhook URL) and the app posts a message
to Slack whenever a task is added, completed or deleted. If it is not set, notifications are simply off.

```powershell
$env:SLACK_WEBHOOK_URL = "https://hooks.slack.com/services/XXX/YYY/ZZZ"
docker run -d -p 9091:8080 -e SLACK_WEBHOOK_URL=$env:SLACK_WEBHOOK_URL --name stm student-task-manager
```
