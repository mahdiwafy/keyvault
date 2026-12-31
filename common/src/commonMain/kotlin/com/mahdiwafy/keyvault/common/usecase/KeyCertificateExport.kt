package com.mahdiwafy.keyvault.common.usecase

import com.mahdiwafy.keyvault.common.io.IO

/** Saves an OpenSSH certificate line as a `-cert.pub` file. */
interface KeyCertificateExport : (String) -> IO<String?>
