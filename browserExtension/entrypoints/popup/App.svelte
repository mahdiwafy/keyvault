<script lang="ts">
  import Snackbar from "../../src/lib/ui/components/Snackbar.svelte";
  import { browser, type Browser } from "wxt/browser";
  import type { ExtensionStatus } from "../../src/lib/background/api";
  import { PopupClient } from "../../src/lib/ui/popupClient";
  import SiteAccessBanner from "./SiteAccessBanner.svelte";
  import StandaloneView from "./StandaloneView.svelte";
  import StatusView from "./StatusView.svelte";
  import Vault from "./Vault.svelte";

  let status = $state.raw<ExtensionStatus>({ kind: "starting" });
  // A call's error belongs to the status screen that started it.
  let statusRevision = $state(0);
  // The active tab: undefined until the query answers, null for none.
  let tabId = $state<number | null | undefined>();
  // Its URL, which opening the popup lets it read (activeTab), kept current as
  // the tab navigates: the banner asks for the site it shows.
  let tabUrl = $state<string | undefined>();
  let footerHeight = $state(0);

  let snackbar = $state<Snackbar>();
  let navigation = $state(0);
  let showStandaloneLogin = $state(false);
  const start = undefined;
  const unpaired = $derived(
    status.kind === "not_paired" && status.pairing.phase === "idle" && !status.upgrading && !status.webSocket,
  );

  const client = new PopupClient((next) => {
    if (status.kind !== next.kind) statusRevision++;
    status = next;
  });

  void browser.tabs.query({ active: true, currentWindow: true }).then(([tab]) => {
    tabId = tab?.id ?? null;
    tabUrl = tab?.url;
  });

  $effect(() => {
    const onUpdated = (id: number, change: Browser.tabs.OnUpdatedInfo) => {
      if (id !== tabId) return;
      if (change.status === "loading" || change.url !== undefined) navigation++;
      if (change.url !== undefined) tabUrl = change.url;
    };
    browser.tabs.onUpdated.addListener(onUpdated);
    return () => browser.tabs.onUpdated.removeListener(onUpdated);
  });
</script>

<!-- The snackbar, fixed to the window, stays above the footer. -->
<div class="shell" style:--popup-footer="{footerHeight}px">
  {#if status.kind === "unlocked"}
    <Vault {client} {tabId} {start} />
  {:else if status.kind === "locked" && status.standalone}
    <StandaloneView {client} account={status.standalone} />
  {:else if showStandaloneLogin}
    <StandaloneView {client} account={null} back={() => (showStandaloneLogin = false)} />
  {:else}
    <StatusView
      {client}
      {status}
      {statusRevision}
      {start}
      choice={unpaired && !!start}
      standalone={() => (showStandaloneLogin = true)}
    />
  {/if}
  <div class="footer" bind:clientHeight={footerHeight}>
    <SiteAccessBanner url={tabUrl} />
  </div>
  {#key navigation}<Snackbar bind:this={snackbar} />{/key}
</div>

<style>
  /* Fills the viewport: see style.css. */
  .shell {
    --snackbar-bottom: calc(16px + var(--popup-footer, 0px));
    position: fixed;
    inset: 0;
    display: flex;
    flex-direction: column;
    overflow: hidden;
    background: var(--surface);
  }

  .footer {
    flex-shrink: 0;
  }
</style>
