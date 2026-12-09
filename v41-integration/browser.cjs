const { chromium } = require("playwright");
const assert = require("node:assert/strict");
(async () => {
  const browser = await chromium.launch({headless:true});
  try {
    const page = await browser.newPage();
    await page.goto("http://127.0.0.1:8091/");
    await page.locator("#token").fill(process.env.V41_BROWSER_TOKEN);
    await page.locator("#load").click();
    await page.waitForFunction(() => document.querySelectorAll("#items tr").length === 4);
    const rows=await page.locator("#items tr").allTextContents();
    for(const item of JSON.parse(process.env.V41_EXPECTED)) assert(rows.some(row=>row.includes(item.titulo)));
    assert.equal(await page.locator("#token").inputValue(),"");
    assert.equal(await page.evaluate(()=>localStorage.length+sessionStorage.length),0);
    console.log("V41_PLAYWRIGHT_REAL_BROWSER=PASS");
  } finally { await browser.close(); }
})().catch(e=>{console.error(e.message);process.exitCode=1;});
