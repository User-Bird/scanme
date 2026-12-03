#!/usr/bin/env python3
"""Creates the 14 teachers of the two masters (semester 1) through the public API."""
import getpass
import json
import urllib.error
import urllib.request

BASE = (input("Site URL [https://scanme.courses]: ").strip() or "https://scanme.courses").rstrip("/")
CODE = getpass.getpass("Teacher access code: ")
PASSWORD = getpass.getpass("Password for all these teachers (8+ characters): ")

IA_EDU = "Intelligence Artificielle, Analyse de Données et Technologies Émergentes pour l'Éducation et la Formation"
GAMING = "Ingénierie & Analytique des Données appliquées à l'Industrie du Gaming"

MORNING = [("08:30", "10:15"), ("10:30", "12:15")]
AFTERNOON = [("13:30", "15:15"), ("15:30", "17:15")]

# letter, specialty, semester, module, day, morning?
COURSES = [
    ("a", IA_EDU, 1, "Compétences professionnelles", "MONDAY", True),
    ("b", IA_EDU, 1, "Programmation Python et Jeux éducatifs", "TUESDAY", True),
    ("c", IA_EDU, 1, "Didactique générale et professionnelle", "WEDNESDAY", True),
    ("d", IA_EDU, 1, "Ingénierie de la formation", "WEDNESDAY", False),
    ("e", IA_EDU, 1, "Psychologie et Apprentissage", "THURSDAY", True),
    ("f", IA_EDU, 1, "Mathématiques appliquées au Machine Learning", "THURSDAY", False),
    ("g", IA_EDU, 1, "Langue étrangère (B)", "FRIDAY", True),
    ("h", GAMING, 1, "Bases de données et Big Data", "MONDAY", True),
    ("i", GAMING, 1, "Compétences Numériques et Transformation Digitale", "MONDAY", False),
    ("j", GAMING, 1, "Fondamentaux de l'Intelligence Artificielle", "TUESDAY", True),
    ("k", GAMING, 1, "Langue étrangère : Anglais", "TUESDAY", False),
    ("l", GAMING, 1, "Mathématiques Appliquées aux Sciences de l'Ingénieur", "WEDNESDAY", False),
    ("m", GAMING, 1, "Programmation Orientée Objet et Architectures Logicielles", "THURSDAY", True),
    ("n", GAMING, 1, "Introduction aux Systèmes Multi Agents", "FRIDAY", False),
]


def call(method, path, body=None):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(
        BASE + path, data=data, method=method,
        headers={"Content-Type": "application/json", "User-Agent": "scanme-seed/1.0"})
    try:
        with urllib.request.urlopen(req, timeout=30) as r:
            return r.status, json.loads(r.read() or b"null")
    except urllib.error.HTTPError as e:
        raw = e.read()
        try:
            return e.code, json.loads(raw)
        except ValueError:
            return e.code, {"message": raw.decode(errors="replace")[:200]}


status, groups = call("GET", "/api/groups")
if status != 200:
    raise SystemExit(f"Cannot read groups ({status}). Is the site and backend running?")
_, modules = call("GET", "/api/modules")
group_id = {(g["specialty"], g["semester"]): g["id"] for g in groups}
module_id = {m["name"]: m["id"] for m in modules}

created = skipped = failed = 0
for letter, specialty, semester, module, day, morning in COURSES:
    email = f"teacher_{letter}@test.com"
    if (specialty, semester) not in group_id or module not in module_id:
        print(f"{email}: group or module missing in the database (start the backend once so the seeder runs)")
        failed += 1
        continue
    body = {
        "accessCode": CODE,
        "firstName": "Teacher",
        "lastName": letter.upper(),
        "email": email,
        "password": PASSWORD,
        "assignments": [{
            "moduleId": module_id[module],
            "groupNameId": group_id[(specialty, semester)],
            "slots": [{"dayOfWeek": day, "startTime": s, "endTime": e}
                      for s, e in (MORNING if morning else AFTERNOON)],
        }],
    }
    status, data = call("POST", "/api/auth/teacher/register", body)
    if status == 200:
        print(f"{email}: created ({module})")
        created += 1
    elif status == 409:
        print(f"{email}: already exists, skipped")
        skipped += 1
    else:
        print(f"{email}: FAILED {status}: {data.get('message')}")
        failed += 1
        if status in (403, 429):      # wrong code or locked out: stop, do not keep guessing
            break

print(f"\nDone: {created} created, {skipped} skipped, {failed} failed")
