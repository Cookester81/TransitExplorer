#!/usr/bin/env python3
"""Check the actual built APK against this source project before installation."""
import argparse
import hashlib
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import zipfile
from dataclasses import dataclass


@dataclass(frozen=True)
class AppVersion:
    app_id: str
    code: int
    name: str


def expected_version(project):
    text = (project / "app/build.gradle").read_text(encoding="utf-8")
    def field(pattern, label):
        matches = re.findall(pattern, text)
        if len(matches) != 1:
            raise ValueError(f"Expected exactly one {label} in app/build.gradle")
        return matches[0]
    return AppVersion(
        field(r"\bapplicationId\s+['\"]([^'\"]+)['\"]", "applicationId"),
        int(field(r"\bversionCode\s+(\d+)\b", "versionCode")),
        field(r"\bversionName\s+['\"]([^'\"]+)['\"]", "versionName"),
    )


def manifest_version(badging):
    line = next((line for line in badging.splitlines() if line.startswith("package: ")), "")
    fields = dict(re.findall(r"(\w+)='([^']*)'", line))
    try:
        return AppVersion(fields["name"], int(fields["versionCode"]), fields["versionName"])
    except (KeyError, ValueError) as err:
        raise ValueError("Could not read package name, versionCode and versionName from APK") from err


def sdk_sort_key(path):
    return tuple(int(n) for n in re.findall(r"\d+", path.name))


def find_aapt(project, explicit=None):
    if explicit:
        found = shutil.which(explicit)
        if found:
            return found
        raise ValueError(f"Cannot execute requested aapt/aapt2: {explicit}")
    for name in ("aapt", "aapt2"):
        found = shutil.which(name)
        if found:
            return found
    roots = [Path(os.environ[key]).expanduser() for key in ("ANDROID_HOME", "ANDROID_SDK_ROOT")
             if os.environ.get(key)]
    local = project / "local.properties"
    if local.is_file():
        for line in local.read_text(encoding="utf-8").splitlines():
            if line.startswith("sdk.dir="):
                # Android Studio's Java properties file may escape backslashes,
                # colons, and spaces in paths.
                value = line.partition("=")[2].replace("\\:", ":").replace("\\ ", " ").replace("\\\\", "\\")
                roots.append(Path(value).expanduser())
                break
    roots.extend([Path.home() / "Android/Sdk", Path.home() / "Android/sdk",
                  Path.home() / "Library/Android/sdk", Path("/opt/android-sdk"), Path("/usr/lib/android-sdk")])
    for root in roots:
        folder = root / "build-tools"
        if not folder.is_dir():
            continue
        for version in sorted(folder.iterdir(), key=sdk_sort_key, reverse=True):
            for name in ("aapt", "aapt2", "aapt.exe", "aapt2.exe"):
                candidate = version / name
                if candidate.is_file() and os.access(candidate, os.X_OK):
                    return str(candidate)
    raise ValueError("Android SDK aapt/aapt2 not found. Set ANDROID_HOME or pass --aapt /path/to/aapt.")


def actual_version(apk, aapt):
    if not apk.is_file() or apk.suffix.lower() != ".apk":
        raise ValueError("Choose an existing .apk file, not a source ZIP or export folder")
    with zipfile.ZipFile(apk) as archive:
        if "AndroidManifest.xml" not in archive.namelist():
            raise ValueError("The selected file is not an Android APK")
    checked = subprocess.run([aapt, "dump", "badging", str(apk)],
                             capture_output=True, text=True, check=False)
    if checked.returncode:
        raise ValueError("aapt could not inspect this APK: " + checked.stderr.strip())
    return manifest_version(checked.stdout)


def sha256(path):
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def copy_verified(apk, directory, version, digest):
    directory.mkdir(parents=True, exist_ok=True)
    destination = directory / f"TransitExplorer_v{version.name}_{apk.stem}.apk"
    if destination.exists():
        if destination.is_file() and sha256(destination) == digest:
            return destination
        raise ValueError(f"Refusing to overwrite a different APK: {destination}")
    created = False
    try:
        with destination.open("xb") as target:
            created = True
            with apk.open("rb") as source:
                shutil.copyfileobj(source, target)
        if sha256(destination) != digest:
            raise ValueError("Copied APK digest differs from verified input")
    except Exception:
        if created:
            destination.unlink(missing_ok=True)
        raise
    return destination


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path, help="Actual signed/output APK to inspect")
    parser.add_argument("--aapt", help="Path to Android SDK aapt or aapt2 executable")
    parser.add_argument("--copy-to", type=Path, help="Optional directory for a version-named copy")
    args = parser.parse_args(argv)
    project = Path(__file__).resolve().parent.parent
    apk = args.apk.expanduser().resolve()
    try:
        expected = expected_version(project)
        actual = actual_version(apk, find_aapt(project, args.aapt))
        print(f"Source : {expected.app_id} v{expected.name} (code {expected.code})")
        print(f"APK    : {actual.app_id} v{actual.name} (code {actual.code})")
        print(f"Path   : {apk}")
        if actual != expected:
            print("VERSION MISMATCH: do not install this APK. Select the newly built/signed file.", file=sys.stderr)
            return 2
        digest = sha256(apk)
        print(f"SHA-256: {digest}")
        print("MATCH: APK package ID, version name and version code match this source.")
        if args.copy_to:
            output = copy_verified(apk, args.copy_to.expanduser().resolve(), actual, digest)
            print(f"Versioned copy: {output}")
        print("Note: this checks the manifest version, not the signing certificate or device installation.")
        return 0
    except (OSError, ValueError, zipfile.BadZipFile) as err:
        print(f"Verification failed: {err}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    sys.exit(main())
