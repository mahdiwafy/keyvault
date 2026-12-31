# Windows MSIX signing

- `keyvault-msix.cer` — public self-signed code-signing certificate (subject `CN=KeyVault`, RSA-4096, 10 years, EKU codeSigning).
  Import it into **Trusted People** (machine store) before installing the sideload MSIX:

  ```powershell
  certutil -addstore -f TrustedPeople .\keyvault-msix.cer
  ```
- `keyvault-msix.pfx` (PFX password in the team password manager / GitHub secret `MSIX_PFX_PASSWORD`) lives outside the repo and is injected in CI through `MSIX_PFX_B64` + `MSIX_PFX_PASSWORD` secrets.
- MSIX `Identity Publisher` must match the certificate subject DN exactly: `CN=KeyVault`.
