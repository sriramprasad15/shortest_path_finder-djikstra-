const rows = 20;
const cols = 20;
let start = null;
let end = null;
let grid = [];
const gridContainer = document.getElementById("grid");
const output = document.getElementById("output");

// Build grid UI + data
for (let r = 0; r < rows; r++) {
  grid[r] = [];
  for (let c = 0; c < cols; c++) {
    const cell = document.createElement("div");
    cell.className = "cell";
    cell.dataset.row = r;
    cell.dataset.col = c;

    cell.addEventListener("click", () => {
      // 1st click: start
      if (!start) {
        start = [r, c];
        cell.classList.add("start");
        return;
      }
      // 2nd click: end
      if (!end && !(r === start[0] && c === start[1])) {
        end = [r, c];
        cell.classList.add("end");
        return;
      }
      // Next clicks: toggle wall (ignore start/end cells)
      if (!(r === start?.[0] && c === start?.[1]) && !(r === end?.[0] && c === end?.[1])) {
        grid[r][c].wall = !grid[r][c].wall;
        cell.classList.toggle("wall");
      }
    });

    gridContainer.appendChild(cell);
    grid[r][c] = { row: r, col: c, wall: false };
  }
}

function clearPathHighlight() {
  document.querySelectorAll(".path").forEach(cell => cell.classList.remove("path"));
}

document.getElementById("runBtn").addEventListener("click", async () => {
  if (!start || !end) {
    alert("Click once to set START (green), again to set END (red). Then add walls, then click Find Path.");
    return;
  }

  clearPathHighlight();

  const payload = { start, end, grid };

  try {
    const res = await fetch("/dijkstra-grid", {   // same-origin (no CORS)
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (!res.ok) {
      output.textContent = `Server error: ${res.status}`;
      return;
    }

    const data = await res.json();

    if (data.distance === -1 || !data.path || data.path.length === 0) {
      output.textContent = "No path found.";
      return;
    }

    output.textContent = `Distance: ${data.distance}`;

    // Highlight the path (skip start/end cells)
    data.path.forEach(([r, c]) => {
      const idx = r * cols + c;
      const cell = gridContainer.children[idx];
      if (!cell.classList.contains("start") && !cell.classList.contains("end")) {
        cell.classList.add("path");
      }
    });
  } catch (e) {
    console.error(e);
    output.textContent = "Failed to fetch path (is the backend running?).";
  }
});


