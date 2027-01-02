<script lang="ts">
  import { t } from "../../src/lib/i18n";
  import Icon from "../../src/lib/ui/components/Icon.svelte";
  import Logo from "../../src/lib/ui/components/Logo.svelte";
  import Wordmark from "../../src/lib/ui/components/Wordmark.svelte";
  import { callErrorCode, type PopupClient } from "../../src/lib/ui/popupClient";

  interface Props {
    client: PopupClient;
    /** Locked standalone account, or null for the sign-in form. */
    account: { server: string; email: string; pinAvailable: boolean } | null;
    back?: () => void;
  }

  let { client, account, back }: Props = $props();

  let server = $state("https://vault.bitwarden.com");
  let email = $state("");
  let password = $state("");
  let twoFactor = $state("");
  let needsTwoFactor = $state(false);
  let pin = $state("");
  // Captured once: the form starts in PIN mode when a PIN exists.
  // svelte-ignore state_referenced_locally
  let usePin = $state(account?.pinAvailable === true);
  let busy = $state(false);
  let error = $state<string | null>(null);

  function errorText(code: string): string {
    switch (code) {
      case "standalone_bad_credentials":
        return t("browser_extension_standalone_error_credentials");
      case "standalone_network_error":
      case "standalone_server_not_found":
        return t("browser_extension_standalone_error_network");
      case "standalone_wrong_password":
        return t("browser_extension_standalone_error_wrong_password");
      case "standalone_wrong_pin":
        return t("browser_extension_standalone_error_wrong_pin");
      case "standalone_pin_disabled":
        return t("browser_extension_standalone_error_pin_disabled");
      default:
        return t("browser_extension_standalone_error_generic");
    }
  }

  async function login(event: SubmitEvent) {
    event.preventDefault();
    busy = true;
    error = null;
    try {
      const result = await client.call("standalone_login", {
        server,
        email,
        password,
        ...(needsTwoFactor ? { twoFactorToken: twoFactor } : {}),
      });
      if (result.twoFactor !== undefined) needsTwoFactor = true;
    } catch (failure) {
      error = errorText(callErrorCode(failure));
    } finally {
      busy = false;
    }
  }

  async function unlock(event: SubmitEvent) {
    event.preventDefault();
    busy = true;
    error = null;
    try {
      await client.call("standalone_unlock", usePin ? { pin } : { password });
    } catch (failure) {
      error = errorText(callErrorCode(failure));
      if (callErrorCode(failure) === "standalone_pin_disabled") usePin = false;
    } finally {
      busy = false;
    }
  }

  async function logout() {
    busy = true;
    try {
      await client.call("standalone_logout", {});
    } finally {
      busy = false;
    }
  }
</script>

<section class="standalone">
  <div class="column">
    <Logo size={56} />
    <Wordmark class="title-large brand" />
    {#if account === null}
      <h1 class="headline-small">{t("browser_extension_standalone_title")}</h1>
      <p class="message body-medium">{t("browser_extension_standalone_text")}</p>
      <form onsubmit={login}>
        <label>
          <span>{t("browser_extension_standalone_server")}</span>
          <input type="url" bind:value={server} placeholder="https://vault.example.com" autocomplete="url" />
        </label>
        <label>
          <span>{t("browser_extension_standalone_email")}</span>
          <input type="email" bind:value={email} autocomplete="username" required />
        </label>
        <label>
          <span>{t("browser_extension_standalone_password")}</span>
          <input type="password" bind:value={password} autocomplete="current-password" required />
        </label>
        {#if needsTwoFactor}
          <p class="message body-medium">{t("browser_extension_standalone_two_factor_text")}</p>
          <label>
            <span>{t("browser_extension_standalone_two_factor")}</span>
            <input inputmode="numeric" autocomplete="one-time-code" bind:value={twoFactor} required />
          </label>
        {/if}
        {#if error}<p class="banner" role="alert"><Icon name="error_outline" />{error}</p>{/if}
        <button class="btn btn-filled" type="submit" disabled={busy}>
          {t("browser_extension_standalone_login_button")}
        </button>
        {#if back}
          <button class="btn btn-text" type="button" onclick={back}>{t("browser_extension_standalone_back")}</button>
        {/if}
      </form>
    {:else}
      <h1 class="headline-small">{t("browser_extension_standalone_unlock_title")}</h1>
      <p class="message body-medium">{account.email}<br />{account.server}</p>
      <form onsubmit={unlock}>
        {#if usePin}
          <label>
            <span>{t("browser_extension_standalone_pin")}</span>
            <!-- svelte-ignore a11y_autofocus -->
            <input type="password" inputmode="numeric" bind:value={pin} autocomplete="off" autofocus required />
          </label>
        {:else}
          <label>
            <span>{t("browser_extension_standalone_password")}</span>
            <!-- svelte-ignore a11y_autofocus -->
            <input type="password" bind:value={password} autocomplete="current-password" autofocus required />
          </label>
        {/if}
        {#if error}<p class="banner" role="alert"><Icon name="error_outline" />{error}</p>{/if}
        <button class="btn btn-filled" type="submit" disabled={busy}>
          <Icon name="lock_open" />
          {t("browser_extension_standalone_unlock_button")}
        </button>
        {#if account.pinAvailable}
          <button class="btn btn-text" type="button" onclick={() => (usePin = !usePin)}>
            {usePin ? t("browser_extension_standalone_use_password") : t("browser_extension_standalone_use_pin")}
          </button>
        {/if}
        <button class="btn btn-text" type="button" disabled={busy} onclick={logout}>
          {t("browser_extension_standalone_logout")}
        </button>
      </form>
    {/if}
  </div>
</section>

<style>
  .standalone {
    display: flex;
    flex: 1;
    min-height: 0;
    overflow-y: auto;
    padding: 24px 16px;
  }
  .column {
    display: flex;
    flex-direction: column;
    align-items: center;
    width: 100%;
    max-width: 320px;
    margin: auto;
    text-align: center;
  }
  .column :global(.brand) {
    margin-top: 12px;
  }
  h1 {
    margin: 24px 0 0;
  }
  .message {
    margin: 8px 0 0;
    color: var(--on-surface-variant);
    overflow-wrap: anywhere;
  }
  form {
    display: flex;
    flex-direction: column;
    gap: 12px;
    width: 100%;
    margin-top: 20px;
  }
  label {
    display: flex;
    flex-direction: column;
    gap: 4px;
    text-align: left;
    font-size: 13px;
    color: var(--on-surface-variant);
  }
  input {
    padding: 10px 12px;
    border: 1px solid var(--outline, #888);
    border-radius: var(--shape-md, 12px);
    background: var(--surface-container, transparent);
    color: var(--on-surface);
    font: inherit;
  }
  .banner {
    display: flex;
    gap: 8px;
    align-items: center;
    margin: 0;
    padding: 10px 12px;
    border-radius: var(--shape-md, 12px);
    background: var(--error-container);
    color: var(--error);
    text-align: left;
  }
</style>
