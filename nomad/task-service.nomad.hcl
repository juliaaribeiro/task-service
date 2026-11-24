# Job do Nomad para o task-service.
# Uso:  nomad job run -var="image=ghcr.io/<usuario>/task-service:<tag>" nomad/task-service.nomad.hcl

variable "image" {
  type        = string
  description = "Imagem Docker do task-service"
  default     = "ghcr.io/SEU_USUARIO/task-service:latest"
}

variable "count" {
  type        = number
  description = "Quantidade de instâncias"
  default     = 2
}

job "task-service" {
  datacenters = ["*"]
  type        = "service"

  # Atualização gradual (equivalente ao RollingUpdate do Kubernetes).
  # Se a nova versão não ficar saudável, o Nomad volta para a anterior.
  update {
    max_parallel      = 1
    min_healthy_time  = "10s"
    healthy_deadline  = "3m"
    progress_deadline = "5m"
    auto_revert       = true
  }

  group "api" {
    count = var.count

    network {
      port "http" {
        to = 8080 # porta dinâmica no host -> 8080 no container
      }
    }

    # Registro no catálogo de serviços nativo do Nomad, com health check HTTP
    service {
      name     = "task-service"
      port     = "http"
      provider = "nomad"

      check {
        name     = "health"
        type     = "http"
        path     = "/actuator/health/readiness"
        interval = "10s"
        timeout  = "3s"
      }
    }

    restart {
      attempts = 3
      interval = "5m"
      delay    = "15s"
      mode     = "delay"
    }

    task "task-service" {
      driver = "docker"

      config {
        image = var.image
        ports = ["http"]
      }

      env {
        APP_PLATFORM = "nomad"
        JAVA_OPTS    = "-XX:MaxRAMPercentage=75"
      }

      resources {
        cpu    = 500 # MHz
        memory = 512 # MB
      }
    }
  }
}
