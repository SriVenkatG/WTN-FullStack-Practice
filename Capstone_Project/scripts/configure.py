"""Create the private local environment file (never overwrite existing credentials)."""
from pathlib import Path
import secrets
import os
root=Path(__file__).resolve().parents[1]
path=root/".env"
settings={
    "MYSQL_ROOT_PASSWORD":secrets.token_hex(24),
    "DB_PASSWORD":secrets.token_hex(24),
    "JWT_SECRET":secrets.token_hex(32),
    "INTERNAL_KEY":secrets.token_hex(32),
    "ADMIN_EMAIL":"admin@wayline.local",
    "ADMIN_PASSWORD":secrets.token_hex(16),
}
try:
    with path.open("x") as f:
        for name,value in settings.items():
            f.write(name+"="+value+"\n")
    try:os.chmod(path,0o600)
    except OSError:pass
    print("Created private .env. Open it locally to retrieve ADMIN_PASSWORD; don't commit or share the file.")
except FileExistsError:
    print(".env already exists. No credentials were changed.")
