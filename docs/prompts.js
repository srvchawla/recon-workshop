const status = document.querySelector(".copy-status");

document.querySelectorAll(".prompt-list li").forEach((item) => {
  const button = item.querySelector("button");
  const command = item.querySelector("code").textContent;

  button.addEventListener("click", async () => {
    try {
      if (!navigator.clipboard) {
        throw new Error("Clipboard API unavailable");
      }
      await navigator.clipboard.writeText(command);
      status.textContent = `Copied ${command}.`;
    } catch (error) {
      status.textContent = `Could not copy ${command}. Select it and copy it manually.`;
    }
  });
});
