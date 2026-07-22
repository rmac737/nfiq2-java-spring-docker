# nfiq2-api-java

API em Spring Boot para calcular score NFIQ2 a partir de imagem WSQ (em Base64).

Arquivos nativos esperados no container:
- libNfiq2Api.so
- nist_plain_tir-ink.yaml

## Endpoints

- `GET /status`
- `POST /getNfiq2`

### Body de `POST /getNfiq2`

```json
{
  "wsqBase64": "<BASE64_DO_ARQUIVO_WSQ>",
  "fingerPosition": 0,
  "ppi": 500
}
```

### Resposta esperada

```json
{
    "score": 35,
    "width": 800,
    "height": 750,
    "fingerPosition": 0,
    "guid": "d197d58a-e963-4647-a8c6-9089709ed160",
    "version": "2.3.0",
    "openCvVersion": "4.10.0"
}
```

## Rodar local (Java 17 + Maven)

```bash
mvn spring-boot:run
```

## Rodar com Docker

```bash
docker compose up --build
```

A API sobe em `http://localhost:8080`.
