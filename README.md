# Employee API — CI/CD mini project

A small Spring Boot REST API intended to practise your Jenkins + Maven + SonarQube + Docker + Trivy + Kubernetes workflow.

## API
- `GET /api/employees` — list employees
- `GET /api/employees/{id}` — get one
- `POST /api/employees` — create (`name`, `email`, `role`)
- `PUT /api/employees/{id}` — update
- `DELETE /api/employees/{id}` — delete
- `GET /actuator/health` — health check

> This starter stores data in memory. Restarting the pod clears it. Add PostgreSQL and persistent storage as a follow-up exercise.

## Run locally
Requires JDK 17 and Maven:
```bash
mvn clean verify
mvn spring-boot:run
```
Try:
```bash
curl http://localhost:8080/api/employees
curl -X POST http://localhost:8080/api/employees -H 'Content-Type: application/json' -d '{"name":"Asha","email":"asha@example.com","role":"Developer"}'
```
Docker:
```bash
mvn clean package
docker build -t employee-api:local .
docker run --rm -p 8080:8080 employee-api:local
```

## Jenkins setup
Create these Jenkins tools/configuration:
1. Maven tool name: `mymaven` (or change Jenkinsfile).
2. SonarQube server name: `mysonar` (or change Jenkinsfile); configure the webhook to `https://YOUR_JENKINS_URL/sonarqube-webhook/`.
3. Jenkins credential ID `dockerhub-creds`, type Username with password, for Docker Hub.
4. Jenkins agent must have Docker, Trivy, kubectl and access to the target Kubernetes cluster.
5. Install/configure Pipeline, Git, Maven Integration, SonarQube Scanner and Credentials plugins.

Update `IMAGE` in Jenkinsfile to your Docker Hub namespace/repository. The sample uses `satyamummidi/employee-api`.

## Pipeline stages
1. Checkout source from Git.
2. Maven clean verify (compile + unit tests + JaCoCo).
3. SonarQube scan and quality gate.
4. Docker image build.
5. Trivy HIGH/CRITICAL vulnerability scan (blocks pipeline on findings).
6. Push build-number and latest tags to Docker Hub.
7. Deploy to Kubernetes and wait for rollout.

## First Kubernetes deployment (manual)
Edit `IMAGE_PLACEHOLDER` in `k8s/deployment.yaml` to your built image, then:
```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl apply -f k8s/hpa.yaml
kubectl get all -n employee-app
kubectl get hpa -n employee-app
```
The Jenkins deploy stage expects the namespace to exist. Create it once with `kubectl apply -f k8s/namespace.yaml`.
For HPA, metrics-server must be installed and `kubectl top nodes` must work.

## Useful troubleshooting
```bash
kubectl get pods -n employee-app
kubectl describe pod -n employee-app POD_NAME
kubectl logs -n employee-app deployment/employee-api
kubectl get events -n employee-app --sort-by=.metadata.creationTimestamp
kubectl rollout history deployment/employee-api -n employee-app
kubectl rollout undo deployment/employee-api -n employee-app
```

## Suggested practice challenges
1. Add PostgreSQL and Kubernetes Secret/ConfigMap; do not hard-code passwords.
2. Add a second service (e.g. notification-service) and deploy both.
3. Add Helm chart and environment-specific values for dev/QA/prod.
4. Add Terraform to provision VPC, subnets, security groups and EKS; keep state in S3.
5. Add ALB Ingress, TLS, rolling updates and rollback stage.
6. Add Prometheus/Grafana monitoring and alerting.
7. Add backup/restore job and resource requests/limits.

## Important
This is a learning project, not production-hardened. Pin base-image versions, scan and patch dependencies, protect Jenkins credentials, restrict Kubernetes RBAC, and use separate deployment environments before production.
