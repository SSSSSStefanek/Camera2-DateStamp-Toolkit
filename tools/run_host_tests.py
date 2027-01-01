#!/usr/bin/env python3
"""Compile and run the platform-neutral Java tests; no Gradle or Android SDK needed."""
from pathlib import Path
import shutil
import subprocess
import tempfile

root = Path(__file__).resolve().parents[1]
java = shutil.which("java")
javac = shutil.which("javac")
if not java:
    raise SystemExit("Install JDK 17+ and add java to PATH.")
compiler = [javac] if javac else [java, "-m", "jdk.compiler/com.sun.tools.javac.Main"]
level = ["--release", "8"] if javac else ["-source", "8", "-target", "8"]
sources = sorted((root / "core/src").rglob("*.java"))
with tempfile.TemporaryDirectory(prefix="date-stamp-test-") as tmp:
    subprocess.run(compiler + level + ["-encoding", "UTF-8", "-d", tmp]
                   + [str(p) for p in sources], check=True)
    subprocess.run([java, "-cp", tmp, "org.phabplus.datestamp.HostTests"], check=True)
