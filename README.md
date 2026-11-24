# task-service — Pipeline de CI/CD para microsserviço

Trabalho final da disciplina: microsserviço de backend com pipeline de CI/CD completo
(Teste → Build → Deploy), manifestos Kubernetes e job do Nomad.

## O microsserviço

API REST de **gerenciamento de tarefas** em **Java 21 + Spring Boot 3**.
Os dados ficam em memória, então o serviço não depende de banco de dados.

| Método | Rota                      | Descrição                                   |
|--------|---------------------------|---------------------------------------------|
| POST   | `/api/tasks`              | Cria tarefa (`{"title": "...", "description": "..."}`) |
| GET    | `/api/tasks?status=...`   | Lista tarefas (filtro opcional por status)  |
| GET    | `/api/tasks/{id}`         | Busca uma tarefa                            |
| PUT    | `/api/tasks/{id}`         | Atualiza título/descrição                   |
| PATCH  | `/api/tasks/{id}/status`  | Muda status: `PENDENTE`, `EM_ANDAMENTO`, `CONCLUIDA` |
| DELETE | `/api/tasks/{id}`         | Remove tarefa                               |
| GET    | `/api/info`               | Versão (commit) e plataforma em que está rodando |
| GET    | `/actuator/health`        | Health check (também `/liveness` e `/readiness`) |

Regra de negócio: uma tarefa `CONCLUIDA` não pode ser reaberta (retorna `409 Conflict`).

## Estrutura do repositório

```
├── src/                          código e testes do microsserviço
├── pom.xml                       build Maven (inclui cobertura com JaCoCo)
├── Dockerfile                    imagem de runtime (JRE 21, usuário não-root)
├── .github/workflows/ci-cd.yml   pipeline de CI/CD (GitHub Actions)
├── k8s/                          manifestos Kubernetes
│   ├── namespace.yaml
│   ├── configmap.yaml
│   ├── deployment.yaml           2 réplicas, rolling update, probes, limites
│   ├── service.yaml
│   ├── hpa.yaml                  autoscaling de 2 a 5 réplicas
│   └── kustomization.yaml        junta tudo e define a imagem
└── nomad/
    └── task-service.nomad.hcl    job do Nomad (docker, health check, auto revert)
```

## Pipeline de CI/CD

Arquivo: `.github/workflows/ci-cd.yml`

```
push na main ─► 1. Teste ─► 2. Build ─┬─► 3. Deploy (Kubernetes)
                                      └─► 3. Deploy (Nomad)
```

1. **Teste** — `mvn verify`: testes unitários (regras de negócio) e de integração
   (API completa com MockMvc), relatório de cobertura JaCoCo. Se um teste falhar, o pipeline para aqui.
2. **Build** — gera o `.jar`, constrói a imagem Docker e publica no GitHub Container Registry
   com a tag do commit (`ghcr.io/<usuario>/task-service:<commit>`) e `latest`.
3. **Deploy** — duas etapas em paralelo:
   - **Kubernetes:** cria um cluster [kind](https://kind.sigs.k8s.io/) dentro do runner,
     aplica os manifestos com `kubectl apply -k k8s/`, espera o `rollout` e faz um teste de fumaça na API.
   - **Nomad:** sobe um agente Nomad em modo dev no runner, executa `nomad job run`,
     espera o deployment ficar saudável e faz um teste de fumaça na API.

Em **pull requests** o pipeline roda Teste e Build (sem publicar a imagem e sem deploy).

> Os clusters de deploy são criados dentro do próprio runner do GitHub Actions, então o pipeline
> funciona sem nenhuma infraestrutura externa nem segredos configurados. Para um cluster real,
> basta trocar a criação do kind / agente dev por credenciais do cluster (kubeconfig ou `NOMAD_ADDR`/`NOMAD_TOKEN` em *secrets*).

## Rodando localmente

```bash
mvn verify                                  # testes
mvn spring-boot:run                         # sobe em http://localhost:8080

mvn package && docker build -t task-service .
docker run -p 8080:8080 task-service

curl -X POST localhost:8080/api/tasks -H 'Content-Type: application/json' -d '{"title":"Estudar"}'
curl localhost:8080/api/tasks
```

Deploy manual:

```bash
# Kubernetes (ajuste a imagem em k8s/kustomization.yaml)
kubectl apply -k k8s/
kubectl rollout status deployment/task-service -n task-service

# Nomad
nomad job run -var="image=ghcr.io/<usuario>/task-service:latest" nomad/task-service.nomad.hcl
```
