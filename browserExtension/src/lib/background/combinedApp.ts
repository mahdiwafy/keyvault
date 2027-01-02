// The app the pages and passkeys talk to: the standalone vault when a direct
// Bitwarden/Vaultwarden account exists, the paired desktop/phone session
// otherwise. Pairing keeps working exactly as before for users who never
// sign in directly; signing out of the standalone vault returns to it.
import type { StandaloneVault } from "../standalone/service";
import type { Capability, RequestOf, RequestType, ResponseOf } from "../protocol/messages";
import type { ExtensionStatus } from "./api";
import type { BackgroundController } from "./controller";
import type { AppAccess } from "./pages";

export class CombinedApp implements AppAccess {
  constructor(
    private readonly desktop: BackgroundController,
    private readonly standalone: StandaloneVault,
  ) {}

  get snapshot(): ExtensionStatus {
    return this.standalone.snapshot ?? this.desktop.snapshot;
  }

  get sessionId(): number | null {
    return this.standalone.active ? this.standalone.sessionId : this.desktop.sessionId;
  }

  get standaloneActive(): boolean {
    return this.standalone.active;
  }

  vaultGuard(): () => boolean {
    return this.standalone.active ? this.standalone.vaultGuard() : this.desktop.vaultGuard();
  }

  supports(capability: Capability): boolean {
    return this.standalone.active ? this.standalone.supports(capability) : this.desktop.supports(capability);
  }

  request<T extends RequestType>(type: T, fields: RequestOf<T>, signal?: AbortSignal): Promise<ResponseOf<T>> {
    return this.standalone.active
      ? this.standalone.request(type, fields, signal)
      : this.desktop.request(type, fields, signal);
  }

  unlock(signal?: AbortSignal): Promise<unknown> {
    return this.standalone.active ? this.standalone.unlock(signal) : this.desktop.unlock(signal);
  }
}
