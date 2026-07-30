# Deploying Uniora to an AWS VM (GitHub → VM auto-deploy)

Backend and frontend are **separate repos with separate, independent
pipelines** — a push to one never touches the other. Both deploy to the same
VM, each with its own compose stack and its own deploy script.

```
BACKEND: git push origin staging
   └─► GitHub Actions (backend repo workflow)
          └─► SSH into the VM
                 └─► uniora-event-orchestration/deploy/deploy.sh
                        ├─ git reset --hard origin/staging   (backend only)
                        ├─ mvn package
                        └─ docker compose up -d --build
                             (postgres, redis, rabbitmq, minio, eureka,
                              config-server, 5 services, gateway)

FRONTEND: git push origin staging
   └─► GitHub Actions (frontend repo workflow)
          └─► SSH into the VM
                 └─► uniora-event-orchestration-fe/deploy/deploy.sh
                        ├─ git reset --hard origin/staging   (frontend only)
                        └─ docker compose up -d --build
                             (next.js frontend + caddy reverse proxy)
```

- Backend repo has ONE `docker-compose.yml` (infra + services). It creates the
  shared docker network `uniora-network`.
- Frontend repo has its own `docker-compose.yml` (frontend + Caddy) that joins
  that network as external — so on a fresh VM the backend must be deployed
  once before the first frontend deploy (its script checks and tells you).
- Public surface: ports **80/443 only** (Caddy → Next.js → `/backend/*`
  proxied server-side to the gateway). Nothing else is reachable from the
  internet — the other exposed ports are blocked by the AWS security group.

---

## Part 1 — Create the VM on AWS (once)

Minimum spec: **2 vCPU / 8 GB RAM / 64 GB disk** — 7 JVMs + Postgres +
RabbitMQ + MinIO + Redis + Next.js need the 8 GB.

### Option A — EC2

1. Console → EC2 → region **ap-southeast-1 (Singapore)** → **Launch instance**.
2. Name `uniora-vm`; AMI **Ubuntu Server 24.04 LTS (x86_64)**; type **t3.large**.
3. **Key pair** → create `uniora-vm-key` (.pem) → `mv` to `~/.ssh/`, `chmod 600`.
4. **Security group**: allow SSH (22) from *My IP*, HTTP (80) and HTTPS (443)
   from Anywhere. Nothing else — the other service ports stay internal.
5. Storage: **64 GB gp3**. Launch.
6. **Elastic IPs → Allocate → Associate** with the instance (static IP so DNS
   and the GitHub `VM_HOST` secret never go stale).

### Option B — Lightsail (simpler, flat $40/mo for the 8 GB plan)

Lightsail console → Create instance → Singapore → Ubuntu 24.04 → **8 GB**
plan → Create. Then Networking tab: attach a **static IP** and open ports
80 + 443 (22 is open by default).

On AWS the default SSH user is **`ubuntu`**:

```bash
ssh -i ~/.ssh/uniora-vm-key.pem ubuntu@<VM_IP>
```

## Part 2 — Prepare the VM (once)

SSH in: `ssh ubuntu@<VM_IP>`

```bash
# Docker
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER
newgrp docker            # or log out/in

# Java 21 + Maven + git (jars are built on the VM)
sudo apt-get update
sudo apt-get install -y openjdk-21-jdk maven git

# Base directory
sudo mkdir -p /opt/uniora
sudo chown $USER:$USER /opt/uniora
```

### 2.1 Deploy keys (read-only GitHub access from the VM)

```bash
ssh-keygen -t ed25519 -f ~/.ssh/uniora_deploy -N "" -C "uniora-vm-deploy"
cat ~/.ssh/uniora_deploy.pub
```

Add that **public** key as a *Deploy key* (read-only, do NOT tick "Allow write
access") in **both** repos on GitHub: *Settings → Deploy keys → Add deploy key*.

> GitHub only allows a key on one repo — if it rejects the second repo,
> generate a second keypair (`~/.ssh/uniora_deploy_fe`) and use a host alias
> in `~/.ssh/config` for the frontend repo.

Tell SSH to use it for github.com — `~/.ssh/config`:

```
Host github.com
    IdentityFile ~/.ssh/uniora_deploy
    IdentitiesOnly yes
```

### 2.2 Clone both repos side by side

```bash
cd /opt/uniora
git clone git@github.com:beyondJANAK/uniora-event-orchestration.git
git clone git@github.com:beyondJANAK/uniora-event-orchestration-fe.git
```

### 2.3 Create the env files (both gitignored, never committed)

**Backend** — `/opt/uniora/uniora-event-orchestration/.env`: copy the variable
names from your local `~/.config/uniora/.env` but generate **fresh production
values** (new DB password, new JWT secrets, real SMTP creds). Also add:

```
JAVA_TOOL_OPTIONS=-Xmx256m
```

**Frontend** — `/opt/uniora/uniora-event-orchestration-fe/.env` (optional):

```
DOMAIN=:80        # later: DOMAIN=yourdomain.com for automatic HTTPS
```

## Part 3 — First deploy (manual, once)

Backend first (it creates the shared network), then frontend:

```bash
/opt/uniora/uniora-event-orchestration/deploy/deploy.sh
/opt/uniora/uniora-event-orchestration-fe/deploy/deploy.sh
```

First run takes a while (Maven downloads + image builds). Then verify:

```bash
docker ps                                        # all containers Up
curl -s http://localhost:8080/actuator/health    # gateway (from inside the VM)
```

From your laptop: open `http://<VM_IP>` — the frontend should load and API
calls should work through `/backend/*`.

## Part 4 — Wire up GitHub Actions (once per repo)

In **both** repos on GitHub → *Settings → Secrets and variables → Actions →
New repository secret*:

| Secret       | Value                                                        |
|--------------|--------------------------------------------------------------|
| `VM_HOST`    | the VM's public IP (or DNS name)                             |
| `VM_USER`    | `ubuntu`                                                     |
| `VM_SSH_KEY` | contents of a **private** key that can SSH into the VM       |

Recommended — dedicated CI key instead of your personal one:

```bash
ssh-keygen -t ed25519 -f ci_key -N ""
ssh-copy-id -i ci_key.pub ubuntu@<VM_IP>
# paste ci_key (the private file) into VM_SSH_KEY, then delete it locally
```

The workflows (`.github/workflows/deploy.yml` in each repo) trigger on every
push to `staging` and can also be run manually from the *Actions* tab
(*workflow_dispatch*). Watch the live log there on the first push.

## Part 5 — Domain + HTTPS (optional, once)

1. Point an `A` record of your domain at the VM's public IP.
2. Set `DOMAIN=yourdomain.com` in `/opt/uniora/uniora-event-orchestration-fe/.env`.
3. `cd /opt/uniora/uniora-event-orchestration-fe && docker compose up -d caddy`

Caddy obtains and renews the Let's Encrypt certificate automatically.

---

## Day-to-day

- **Deploy backend:** push to `staging` in the backend repo — only the backend
  stack redeploys.
- **Deploy frontend:** push to `staging` in the frontend repo — only the
  frontend + Caddy redeploy.
- **Deploy another branch manually:** `DEPLOY_BRANCH=dev deploy/deploy.sh` on
  the VM (in whichever repo you want).
- **Logs:** `docker logs -f uniora-gateway` (or any container name).
- **Rollback:** `git revert <bad-commit> && git push origin staging` — the
  pipeline redeploys the reverted state.

## Troubleshooting

| Symptom | Check |
|---|---|
| Action fails at SSH step | `VM_HOST`/`VM_USER`/`VM_SSH_KEY` secrets; security group allows port 22 |
| `deploy.sh: .env is missing` | create `/opt/uniora/uniora-event-orchestration/.env` (Part 2.3) |
| `network uniora-network not found` (frontend stack) | start the backend stack first — it creates the network |
| Containers restart-looping | `docker logs <name>`; usually a wrong value in `.env` |
| Out of memory | confirm `JAVA_TOOL_OPTIONS=-Xmx256m` in `.env`; consider B4ms |
| Frontend loads, API fails | `docker logs uniora-frontend` — `GATEWAY_URL` must be `http://gateway:8080`; is the gateway container healthy? |
| HTTPS not issued | DNS A record propagated? `DOMAIN` set in FE `.env`? `docker logs uniora-caddy` |
