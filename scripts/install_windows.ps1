# Installs the signed sideload KeyVault MSIX next to this script.
# Run from an elevated PowerShell. The -store.msix flavor is unsigned and
# must never be installed directly.
$ErrorActionPreference = "Stop"
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
$cert = Get-ChildItem -Path $here -Recurse -Filter "keyvault-msix.cer" | Select-Object -First 1 -ExpandProperty FullName
$msix = Get-ChildItem -Path $here -Recurse -Filter "KeyVault-*-x64.msix" |
  Where-Object { $_.Name -notlike "*-store.msix" } |
  Select-Object -First 1
if (-not $msix) { throw "Sideload MSIX (KeyVault-*-x64.msix) not found next to this script." }
if ($cert) {
  Import-Certificate -FilePath $cert -CertStoreLocation Cert:\LocalMachine\TrustedPeople | Out-Null
}
Add-AppxPackage -Path $msix.FullName
Get-AppxPackage MahdiWafy.KeyVault | Select-Object Name, Version, InstallLocation
