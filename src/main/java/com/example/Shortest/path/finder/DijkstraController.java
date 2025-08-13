package com.example.Shortest.path.finder;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
public class DijkstraController {

    // ==== Request/Response for GRID mode ====

    static class Cell {
        public int row;
        public int col;
        public boolean wall;
    }

    static class DijkstraGridRequest {
        public int[] start;   // [row, col]
        public int[] end;     // [row, col]
        public Cell[][] grid; // grid[r][c] with {row,col,wall}
    }

    static class DijkstraResponse {
        public int distance;
        public List<int[]> path; // list of [r,c]

        public DijkstraResponse(int distance, List<int[]> path) {
            this.distance = distance;
            this.path = path;
        }
    }

    @PostMapping("/dijkstra-grid")
    public DijkstraResponse runGridDijkstra(
            @org.springframework.web.bind.annotation.RequestBody DijkstraGridRequest req
    ) {
        int rows = req.grid.length;
        int cols = req.grid[0].length;

        int[][] dist = new int[rows][cols];
        for (int[] row : dist) Arrays.fill(row, Integer.MAX_VALUE);

        int[][] prevR = new int[rows][cols];
        int[][] prevC = new int[rows][cols];
        for (int[] row : prevR) Arrays.fill(row, -1);
        for (int[] row : prevC) Arrays.fill(row, -1);

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[2]));
        dist[req.start[0]][req.start[1]] = 0;
        pq.add(new int[]{req.start[0], req.start[1], 0});

        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1}};

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int r = cur[0], c = cur[1], d = cur[2];
            if (d != dist[r][c]) continue;       // stale
            if (r == req.end[0] && c == req.end[1]) break;

            for (int[] dir : dirs) {
                int nr = r + dir[0], nc = c + dir[1];
                if (nr < 0 || nc < 0 || nr >= rows || nc >= cols) continue;
                if (req.grid[nr][nc].wall) continue;
                int nd = d + 1; // edges weigh 1
                if (nd < dist[nr][nc]) {
                    dist[nr][nc] = nd;
                    prevR[nr][nc] = r;
                    prevC[nr][nc] = c;
                    pq.add(new int[]{nr, nc, nd});
                }
            }
        }

        int er = req.end[0], ec = req.end[1];
        if (dist[er][ec] == Integer.MAX_VALUE) {
            return new DijkstraResponse(-1, new ArrayList<>());
        }

        List<int[]> path = new ArrayList<>();
        for (int r = er, c = ec; r != -1 && c != -1; ) {
            path.add(new int[]{r, c});
            int pr = prevR[r][c], pc = prevC[r][c];
            r = pr; c = pc;
        }
        Collections.reverse(path);
        return new DijkstraResponse(dist[er][ec], path);
    }
}
