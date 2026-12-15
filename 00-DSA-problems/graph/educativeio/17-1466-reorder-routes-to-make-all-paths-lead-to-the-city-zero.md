# **1466. Reorder Routes to Make All Paths Lead to the City Zero**

**Difficulty:** Medium\
**Pattern:** Graph + Tree + DFS/BFS + Direction Tracking

## **0. Simplify the problem statement**

We are given:

- `n` cities numbered from `0` to `n - 1`.
- Exactly `n - 1` roads.
- Every road connects two cities.
- The roads are **directed**, meaning we can travel only in the specified direction.

Since there are `n` cities and `n - 1` roads, and the problem guarantees the network is a tree, there is exactly one undirected path between any two cities.

Our goal:

**Make every city capable of reaching city&#x20;**`0`**&#x20;by changing the direction of the minimum number of roads.**

For example:

```
n = 6

connections = [
    [0, 1],
    [1, 3],
    [2, 3],
    [4, 0],
    [4, 5]
]
```

Initially, the roads look like:

\#chatgpt-mermaid-\_r_a4f\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_a4f\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_a4f\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_a4f\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_a4f\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_a4f\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_a4f\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_a4f\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_a4f\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_a4f\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4f\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4f\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_a4f\_ p{margin:0;}#chatgpt-mermaid-\_r_a4f\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_a4f\_ .label text,#chatgpt-mermaid-\_r_a4f\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ .node rect,#chatgpt-mermaid-\_r_a4f\_ .node circle,#chatgpt-mermaid-\_r_a4f\_ .node ellipse,#chatgpt-mermaid-\_r_a4f\_ .node polygon,#chatgpt-mermaid-\_r_a4f\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ .rough-node .label text,#chatgpt-mermaid-\_r_a4f\_ .node .label text,#chatgpt-mermaid-\_r_a4f\_ .image-shape .label,#chatgpt-mermaid-\_r_a4f\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_a4f\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ .rough-node .label,#chatgpt-mermaid-\_r_a4f\_ .node .label,#chatgpt-mermaid-\_r_a4f\_ .image-shape .label,#chatgpt-mermaid-\_r_a4f\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_a4f\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_a4f\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4f\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4f\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_a4f\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_a4f\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_a4f\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_a4f\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_a4f\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_a4f\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4f\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_a4f\_ .icon-shape,#chatgpt-mermaid-\_r_a4f\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_a4f\_ .icon-shape p,#chatgpt-mermaid-\_r_a4f\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_a4f\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_a4f\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_a4f\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_a4f\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_a4f\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_a4f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_a4f\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_a4f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_a4f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4f\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_a4f\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4f\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_a4f\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_a4f\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_a4f\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_a4f\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ .node rect,#chatgpt-mermaid-\_r_a4f\_ .node circle,#chatgpt-mermaid-\_r_a4f\_ .node ellipse,#chatgpt-mermaid-\_r_a4f\_ .node polygon,#chatgpt-mermaid-\_r_a4f\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_a4f\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_a4f\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_a4f\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_a4f\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4f\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}013245

We want every city to be able to reach city `0`.

One possible arrangement is:

\#chatgpt-mermaid-\_r_a4g\_{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;fill:rgb(237, 237, 237);}@keyframes edge-animation-frame{from{stroke-dashoffset:0;}}@keyframes dash{to{stroke-dashoffset:0;}}#chatgpt-mermaid-\_r_a4g\_ .edge-animation-slow{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 50s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_a4g\_ .edge-animation-fast{stroke-dasharray:9,5!important;stroke-dashoffset:900;animation:dash 20s linear infinite;stroke-linecap:round;}#chatgpt-mermaid-\_r_a4g\_ .error-icon{fill:rgb(48, 48, 48);}#chatgpt-mermaid-\_r_a4g\_ .error-text{fill:rgb(237, 237, 237);stroke:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ .edge-thickness-normal{stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ .edge-thickness-thick{stroke-width:3.5px;}#chatgpt-mermaid-\_r_a4g\_ .edge-pattern-solid{stroke-dasharray:0;}#chatgpt-mermaid-\_r_a4g\_ .edge-thickness-invisible{stroke-width:0;fill:none;}#chatgpt-mermaid-\_r_a4g\_ .edge-pattern-dashed{stroke-dasharray:3;}#chatgpt-mermaid-\_r_a4g\_ .edge-pattern-dotted{stroke-dasharray:2;}#chatgpt-mermaid-\_r_a4g\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4g\_ .marker.cross{stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4g\_ svg{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:16px;}#chatgpt-mermaid-\_r_a4g\_ p{margin:0;}#chatgpt-mermaid-\_r_a4g\_ .label{font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ .cluster-label text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ .cluster-label span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ .cluster-label span p{background-color:transparent;}#chatgpt-mermaid-\_r_a4g\_ .label text,#chatgpt-mermaid-\_r_a4g\_ span{fill:rgb(237, 237, 237);color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ .node rect,#chatgpt-mermaid-\_r_a4g\_ .node circle,#chatgpt-mermaid-\_r_a4g\_ .node ellipse,#chatgpt-mermaid-\_r_a4g\_ .node polygon,#chatgpt-mermaid-\_r_a4g\_ .node path{fill:rgb(9, 23, 44);stroke:rgb(31, 78, 148);stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ .rough-node .label text,#chatgpt-mermaid-\_r_a4g\_ .node .label text,#chatgpt-mermaid-\_r_a4g\_ .image-shape .label,#chatgpt-mermaid-\_r_a4g\_ .icon-shape .label{text-anchor:middle;}#chatgpt-mermaid-\_r_a4g\_ .node .katex path{fill:#000;stroke:#000;stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ .rough-node .label,#chatgpt-mermaid-\_r_a4g\_ .node .label,#chatgpt-mermaid-\_r_a4g\_ .image-shape .label,#chatgpt-mermaid-\_r_a4g\_ .icon-shape .label{text-align:center;}#chatgpt-mermaid-\_r_a4g\_ .node.clickable{cursor:pointer;}#chatgpt-mermaid-\_r_a4g\_ .root .anchor path{fill:rgb(175, 175, 175)!important;stroke-width:0;stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4g\_ .arrowheadPath{fill:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4g\_ .edgePath .path{stroke:rgb(175, 175, 175);stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ .flowchart-link{stroke:rgb(175, 175, 175);fill:none;}#chatgpt-mermaid-\_r_a4g\_ .edgeLabel{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_a4g\_ .edgeLabel p{background-color:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_a4g\_ .edgeLabel rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_a4g\_ .labelBkg{background-color:rgba(0, 0, 0, 0.5);}#chatgpt-mermaid-\_r_a4g\_ .cluster rect{fill:rgb(48, 48, 48);stroke:rgba(255, 255, 255, 0.15);stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ .cluster text{fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ .cluster span{color:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ div.mermaidTooltip{position:absolute;text-align:center;max-width:200px;padding:2px;font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;font-size:12px;background:rgb(48, 48, 48);border:1px solid rgba(255, 255, 255, 0.15);border-radius:2px;pointer-events:none;z-index:100;}#chatgpt-mermaid-\_r_a4g\_ .flowchartTitleText{text-anchor:middle;font-size:18px;fill:rgb(237, 237, 237);}#chatgpt-mermaid-\_r_a4g\_ rect.text{fill:none;stroke-width:0;}#chatgpt-mermaid-\_r_a4g\_ .icon-shape,#chatgpt-mermaid-\_r_a4g\_ .image-shape{background-color:rgb(0, 0, 0);text-align:center;}#chatgpt-mermaid-\_r_a4g\_ .icon-shape p,#chatgpt-mermaid-\_r_a4g\_ .image-shape p{background-color:rgb(0, 0, 0);padding:2px;}#chatgpt-mermaid-\_r_a4g\_ .icon-shape .label rect,#chatgpt-mermaid-\_r_a4g\_ .image-shape .label rect{opacity:0.5;background-color:rgb(0, 0, 0);fill:rgb(0, 0, 0);}#chatgpt-mermaid-\_r_a4g\_ .label-icon{display:inline-block;height:1em;overflow:visible;vertical-align:-0.125em;}#chatgpt-mermaid-\_r_a4g\_ .node .label-icon path{fill:currentColor;stroke:revert;stroke-width:revert;}#chatgpt-mermaid-\_r_a4g\_ .node .neo-node{stroke:rgb(31, 78, 148);}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].node rect,#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].cluster rect,#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].node polygon{stroke:url(#chatgpt-mermaid-\_r_a4g\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].swimlane.cluster rect{filter:none;}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].node path{stroke:url(#chatgpt-mermaid-\_r_a4g\_-gradient);stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].node .outer-path{filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].node .neo-line path{stroke:rgb(31, 78, 148);filter:none;}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].node circle{stroke:url(#chatgpt-mermaid-\_r_a4g\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].node circle .state-start{fill:#000000;}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].icon-shape .icon{fill:url(#chatgpt-mermaid-\_r_a4g\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4g\_ [data-look="neo"].icon-shape .icon-neo path{stroke:url(#chatgpt-mermaid-\_r_a4g\_-gradient);filter:drop-shadow( 1px 2px 2px rgba(185,185,185,1));}#chatgpt-mermaid-\_r_a4g\_ .node text{font-size:14px;font-weight:600;letter-spacing:normal;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_a4g\_ .edgeLabels text{font-size:13px;font-weight:600;letter-spacing:-0.08px;fill:rgb(153, 206, 255);}#chatgpt-mermaid-\_r_a4g\_ .node tspan[font-weight="normal"],#chatgpt-mermaid-\_r_a4g\_ .edgeLabels tspan[font-weight="normal"]{font-weight:600;}#chatgpt-mermaid-\_r_a4g\_ .edgeLabel .label rect{opacity:1;rx:13px;ry:13px;fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ .node rect,#chatgpt-mermaid-\_r_a4g\_ .node circle,#chatgpt-mermaid-\_r_a4g\_ .node ellipse,#chatgpt-mermaid-\_r_a4g\_ .node polygon,#chatgpt-mermaid-\_r_a4g\_ .node path{fill:rgb(0, 40, 77);stroke:rgba(255, 255, 255, 0.1);stroke-width:1px;}#chatgpt-mermaid-\_r_a4g\_ .node rect{rx:16px;ry:16px;}#chatgpt-mermaid-\_r_a4g\_ .mermaid-decision .label-container{fill:rgb(0, 14, 26);stroke:rgb(26, 62, 95);stroke-dasharray:2px,2px;}#chatgpt-mermaid-\_r_a4g\_ .edgePaths .flowchart-link{stroke:rgb(175, 175, 175);stroke-width:1px;stroke-linecap:round;stroke-linejoin:round;}#chatgpt-mermaid-\_r_a4g\_ .marker{fill:rgb(175, 175, 175);stroke:rgb(175, 175, 175);}#chatgpt-mermaid-\_r_a4g\_ :root{--mermaid-font-family:-apple-system-body,ui-sans-serif,-apple-system,system-ui,Segoe UI,Helvetica,Apple Color Emoji,Arial,sans-serif,Segoe UI Emoji,Segoe UI Symbol;}103245

We changed three roads:

- `0 -> 1` becomes `1 -> 0`.
- `1 -> 3` becomes `3 -> 1`.
- `4 -> 5` becomes `5 -> 4`.

Answer = **3**.

## **1. Clarifying questions to ask the interviewer**

Before implementing, clarify:

**Q1. Is the underlying graph guaranteed to be a tree?**

Why?

A tree has exactly one undirected path between any two nodes. This makes the problem significantly simpler because there is only one route each city can use to reach city `0`.

The problem explicitly guarantees this.

**Q2. Can we reverse an edge in either direction at a cost of exactly one?**

Why?

We need to know whether every direction change has equal cost.

The problem assumes every reversal costs one.

**Q3. Do we need the actual edges to reverse or only the minimum count?**

Why?

If only the count is required, we can avoid maintaining a list of modified edges.

The problem asks only for the minimum count.

**Q4. Can the graph contain disconnected components or cycles?**

Why?

Our DFS/BFS traversal and visited-array handling depend on the graph structure.

The problem guarantees a connected tree.

## **2. Core intuition: Root the tree at city 0**

This is the most important observation.

Imagine temporarily ignoring all edge directions.

Now root the tree at city `0`.

Every other city has:

- A parent: the city closer to `0`.
- Children: cities farther away from `0`.

For every city to reach `0`, each road must ultimately point from the child toward its parent.

For example:

```
        0
        |
        1
       / \
      2   3
```

The required directions are:

```
        0
        ↑
        1
       ↑ ↑
      2   3
```

Or equivalently:

```
2 → 1 → 0
3 → 1 → 0
```

Now comes the key observation.

When traversing from parent to child:

- If the original direction is `parent -> child`, we must reverse it. Cost = 1.
- If the original direction is `child -> parent`, it is already correct. Cost = 0.

Therefore:

**Whenever DFS/BFS travels from a parent to a child, count one if the original road points in the same direction as the traversal.**

That's the entire problem!

### **Example walkthrough**

Input:

```
n = 6;

connections = new int[][] {
    {0, 1},
    {1, 3},
    {2, 3},
    {4, 0},
    {4, 5}
};
```

We construct an undirected adjacency list while remembering the original direction.

For every directed edge `a -> b`, store:

```
a -> b : cost 1
b -> a : cost 0
```

Why?

When traversing from `a` to `b`, we are moving away from city `0` if `a` is the parent. The road points away from the capital, so it must be reversed.

When traversing from `b` to `a`, the road points toward the capital, so no reversal is necessary.

Our adjacency list conceptually looks like:

```
0: (1, 1), (4, 0)
1: (0, 0), (3, 1)
2: (3, 1)
3: (1, 0), (2, 0)
4: (0, 1), (5, 1)
5: (4, 0)
```

Here, each pair represents:

```
(neighbor, reversalCost)
```

Run DFS from city `0`:

| Traversal | Original edge | Reversal needed? | Cost |
| --------- | ------------- | ---------------- | ---- |
| 0 → 1     | 0 → 1         | Yes              | 1    |
| 1 → 3     | 1 → 3         | Yes              | 1    |
| 3 → 2     | 2 → 3         | No               | 0    |
| 0 → 4     | 4 → 0         | No               | 0    |
| 4 → 5     | 4 → 5         | Yes              | 1    |

Total:

```
1 + 1 + 0 + 0 + 1 = 3
```

Answer = `3`.

## **3. Edge cases to watch out for**

| Edge case                             | Expected behavior                      |
| ------------------------------------- | -------------------------------------- |
| All roads already point toward city 0 | Return `0`                             |
| All roads point away from city 0      | Return `n - 1`                         |
| Only two cities                       | Return either `0` or `1`               |
| City 0 has multiple children          | Evaluate every outgoing road           |
| Deep tree (chain)                     | DFS recursion can cause stack overflow |
| Different traversal orders            | Answer remains the same                |

**Important Java interview point:** Although recursive DFS is easy to understand, `n` can be as large as `50,000`. A highly skewed tree can cause `StackOverflowError` in Java.

Therefore, iterative DFS or BFS is safer for production-quality Java code.

# **4. All possible solutions**

## **Approach 1: Brute Force — Try every possible orientation**

**Mental model:** Every road has two possible orientations. We could enumerate every possible combination and check whether all cities can reach city `0`.

With `n - 1` edges, there are:

\\[ 2^{n-1} \\]

possible orientations.

For each orientation, we can check whether all nodes can reach city `0` and track the minimum number of reversals.

This is useful for understanding the problem but completely impractical for the given constraints.

```java
class Solution {

    public int minReorder(int n, int[][] connections) {

        /*
         * BRUTE FORCE: ENUMERATE ALL EDGE ORIENTATIONS
         *
         * There are n - 1 edges.
         *
         * Every edge has two possible orientations:
         * 1. Keep the original direction.
         * 2. Reverse the original direction.
         *
         * Therefore, total possible configurations:
         *
         *                  2^(n - 1)
         *
         * For every configuration:
         * 1. Construct the resulting directed graph.
         * 2. Check whether every city can reach city 0.
         * 3. Count the number of reversed edges.
         * 4. Maintain the minimum valid count.
         *
         * Time Complexity:
         * O(2^(n-1) * (V + E))
         *
         * Since E = V - 1:
         * O(2^(n-1) * n)
         *
         * Space Complexity:
         * O(V + E) = O(n)
         *
         * This is NOT suitable for the constraints.
         *
         * It is included to understand the search space.
         */
        return -1;
    }
}
```

We should immediately look for a way to avoid enumerating all possible orientations.

The tree property gives us exactly that opportunity.

## **Approach 2: DFS — Recursive**

This is the most intuitive solution.

We:

1. Construct an adjacency list.
2. Store the reversal cost alongside every neighbor.
3. Start DFS from city `0`.
4. Add the reversal cost whenever we visit a new city.
5. Return the accumulated result.

### **Java 24 solution**

```java
import java.util.*;

class Solution {

    /*
     * Represents a neighboring city and the cost of reversing
     * the original road when traversing in this direction.
     */
    record Edge(int to, int cost) {}

    private int reversals = 0;

    public int minReorder(int n, int[][] connections) {

        /*
         * STEP 1: BUILD THE ADJACENCY LIST
         *
         * Although the original graph is directed, we construct
         * an UNDIRECTED adjacency list for traversal.
         *
         * Why?
         *
         * We need to explore the entire tree regardless of
         * the original edge direction.
         *
         * For every original directed edge:
         *
         *       a -> b
         *
         * Add:
         *
         *       a -> (b, 1)
         *       b -> (a, 0)
         *
         * Explanation:
         *
         * If we traverse a -> b:
         * The original road points away from the capital
         * when a is the parent. We need to reverse it.
         * Cost = 1.
         *
         * If we traverse b -> a:
         * The original road already points toward the parent.
         * No reversal is needed.
         * Cost = 0.
         *
         * We do not actually change the graph.
         * We only calculate the number of required reversals.
         */

        List<Edge>[] graph = new ArrayList[n];

        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }

        for (int[] connection : connections) {

            int a = connection[0];
            int b = connection[1];

            graph[a].add(new Edge(b, 1));
            graph[b].add(new Edge(a, 0));
        }

        /*
         * STEP 2: START DFS FROM CITY 0
         *
         * City 0 is our root.
         *
         * Every traversal from parent to child tells us
         * whether the corresponding road needs reversal.
         */

        boolean[] visited = new boolean[n];

        reversals = 0;

        dfs(0, graph, visited);

        return reversals;
    }

    private void dfs(
            int city,
            List<Edge>[] graph,
            boolean[] visited
    ) {

        /*
         * Mark the current city as visited.
         *
         * This prevents us from visiting the parent again.
         *
         * Technically, the graph is a tree, so there are no
         * cycles. However, every undirected edge is represented
         * twice in our adjacency list.
         *
         * Therefore, visited is necessary.
         */

        visited[city] = true;

        /*
         * Explore every neighboring city.
         */

        for (Edge edge : graph[city]) {

            int neighbor = edge.to();

            /*
             * Skip already visited cities.
             *
             * This prevents traversing back to the parent.
             */

            if (visited[neighbor]) {
                continue;
            }

            /*
             * If cost = 1:
             *
             * The original road points from the current city
             * toward the neighbor.
             *
             * Since current city is the parent and neighbor
             * is the child, the road points away from city 0.
             *
             * We must reverse it.
             *
             * If cost = 0:
             *
             * The original road already points from child
             * toward parent.
             *
             * No reversal is needed.
             */

            reversals += edge.cost();

            /*
             * Continue exploring the child's subtree.
             */

            dfs(neighbor, graph, visited);
        }
    }
}
```

### **Complexity analysis**

Let:

- `V` = number of cities.
- `E` = number of roads.

For a tree:

\\[ E = V - 1 \\]

**Time Complexity:**

\\[ O(V + E) = O(n) \\]

Why?

- Building the adjacency list takes `O(E)`.
- DFS visits every vertex exactly once: `O(V)`.
- Every undirected edge is examined twice: `O(2E) = O(E)`.

Therefore:

\\[ \boxed{O(n)} \\]

**Space Complexity:**

\\[ O(V + E) + O(V) + O(H) \\]

Where:

- Adjacency list: `O(V + E)`.
- Visited array: `O(V)`.
- Recursive call stack: `O(H)`, where `H` is tree height.

Overall:

\\[ \boxed{O(n)} \\]

However, the recursive call stack can reach `O(n)` for a skewed tree and may cause `StackOverflowError`.

## **Approach 3: BFS — Iterative**

Instead of recursively exploring the tree, we can use a queue.

This avoids recursion and is safe for deep trees.

### **Mental model**

Start at city `0`.

For every city removed from the queue:

1. Explore its unvisited neighbors.
2. Add the corresponding reversal cost.
3. Mark each neighbor visited.
4. Add it to the queue.

The logic is exactly the same as DFS.

Only the traversal mechanism changes.

### **Java 24 solution**

```java
import java.util.*;

class Solution {

    record Edge(int to, int cost) {}

    public int minReorder(int n, int[][] connections) {

        /*
         * STEP 1: BUILD UNDIRECTED ADJACENCY LIST
         *
         * For every original directed edge:
         *
         *       a -> b
         *
         * Store:
         *
         *       a -> (b, 1)
         *       b -> (a, 0)
         *
         * The cost indicates whether the road must be reversed
         * when traversing from the current city to its neighbor.
         */

        List<Edge>[] graph = new ArrayList[n];

        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }

        for (int[] connection : connections) {

            int a = connection[0];
            int b = connection[1];

            graph[a].add(new Edge(b, 1));
            graph[b].add(new Edge(a, 0));
        }

        /*
         * STEP 2: INITIALIZE BFS
         *
         * Start from capital city 0.
         *
         * We mark cities visited when ENQUEUING them.
         *
         * Why?
         *
         * This guarantees that each city enters the queue
         * at most once.
         */

        Queue<Integer> queue = new ArrayDeque<>();

        boolean[] visited = new boolean[n];

        queue.offer(0);
        visited[0] = true;

        int reversals = 0;

        /*
         * STEP 3: BFS TRAVERSAL
         */

        while (!queue.isEmpty()) {

            int city = queue.poll();

            /*
             * Explore all adjacent cities.
             */

            for (Edge edge : graph[city]) {

                int neighbor = edge.to();

                /*
                 * Skip already visited cities.
                 *
                 * In this rooted traversal, visited cities
                 * represent the current city and its ancestors
                 * or previously explored nodes.
                 */

                if (visited[neighbor]) {
                    continue;
                }

                /*
                 * Add the reversal cost.
                 *
                 * cost = 1:
                 * Original direction is parent -> child.
                 * Reverse the road.
                 *
                 * cost = 0:
                 * Original direction is child -> parent.
                 * Keep the road unchanged.
                 */

                reversals += edge.cost();

                /*
                 * Mark before inserting into the queue.
                 */

                visited[neighbor] = true;

                queue.offer(neighbor);
            }
        }

        return reversals;
    }
}
```

### **Complexity analysis**

**Time Complexity:**

\\[ \boxed{O(V + E) = O(n)} \\]

- Building adjacency list: `O(E)`.
- Every city is enqueued and dequeued once: `O(V)`.
- Every edge is examined twice: `O(E)`.

**Space Complexity:**

\\[ \boxed{O(V + E) = O(n)} \\]

- Adjacency list: `O(V + E)`.
- Visited array: `O(V)`.
- Queue: `O(V)` in the worst case.

Unlike recursive DFS, BFS does not consume the Java call stack.

## **Approach 4: Iterative DFS — Using Stack**

We can also implement DFS iteratively using an explicit stack.

This provides DFS traversal without recursion.

```java
import java.util.*;

class Solution {

    record Edge(int to, int cost) {}

    /*
     * Stores the current city and its parent.
     *
     * We could also use a visited array, but storing the parent
     * is sufficient because the underlying graph is a tree.
     */
    record State(int city, int parent) {}

    public int minReorder(int n, int[][] connections) {

        /*
         * STEP 1: BUILD ADJACENCY LIST
         *
         * Original edge a -> b:
         *
         * a -> (b, 1)
         * b -> (a, 0)
         */

        List<Edge>[] graph = new ArrayList[n];

        for (int i = 0; i < n; i++) {
            graph[i] = new ArrayList<>();
        }

        for (int[] connection : connections) {

            int a = connection[0];
            int b = connection[1];

            graph[a].add(new Edge(b, 1));
            graph[b].add(new Edge(a, 0));
        }

        /*
         * STEP 2: INITIALIZE STACK
         *
         * Root the tree at city 0.
         */

        Deque<State> stack = new ArrayDeque<>();

        stack.push(new State(0, -1));

        int reversals = 0;

        /*
         * STEP 3: ITERATIVE DFS
         */

        while (!stack.isEmpty()) {

            State current = stack.pop();

            int city = current.city();
            int parent = current.parent();

            /*
             * Explore all neighbors.
             */

            for (Edge edge : graph[city]) {

                int neighbor = edge.to();

                /*
                 * Since this is a tree, skipping the parent
                 * is sufficient to avoid revisiting nodes.
                 */

                if (neighbor == parent) {
                    continue;
                }

                /*
                 * Count whether this edge needs reversal.
                 */

                reversals += edge.cost();

                /*
                 * Continue DFS from the neighbor.
                 */

                stack.push(new State(neighbor, city));
            }
        }

        return reversals;
    }
}
```

### **Complexity analysis**

**Time Complexity:**

\\[ \boxed{O(n)} \\]

Every city and road is processed a constant number of times.

**Space Complexity:**

\\[ \boxed{O(n)} \\]

- Adjacency list: `O(n)`.
- Explicit stack: `O(n)` worst case.

No recursive stack overflow.

# **5. Which solution should we use in an interview?**

| Approach      | Time        | Auxiliary space | Recommendation                |
| ------------- | ----------- | --------------- | ----------------------------- |
| Brute force   | Exponential | O(n)            | Not practical                 |
| Recursive DFS | O(n)        | O(n)            | Best for explaining intuition |
| BFS           | O(n)        | O(n)            | Excellent practical solution  |
| Iterative DFS | O(n)        | O(n)            | Excellent practical solution  |

**My recommendation:**

Present recursive DFS first because it communicates the core intuition very clearly.

Then explain that Java recursion can overflow for a tree with 50,000 nodes.

Finally, implement iterative DFS or BFS.

For production Java code, I would choose iterative DFS or BFS.

# **6. Interviewer follow-up questions**

### **Q1. Why do we need an undirected adjacency list when the original graph is directed?**

Because we need to explore the entire tree starting from city `0`, regardless of the original road directions.

The original directions are preserved through the associated reversal costs.

The undirected adjacency list allows traversal in both directions without actually changing the roads.

### **Q2. Why do we assign cost 1 to&#x20;**`a -> b`**&#x20;and cost 0 to&#x20;**`b -> a`**?**

For an original road:

```
a → b
```

We store:

```
a → (b, 1)
b → (a, 0)
```

When traversing from parent to child:

- `1` means the road points away from the capital and must be reversed.
- `0` means the road points toward the capital and is already correct.

### **Q3. Why is a greedy approach sufficient?**

Because the underlying graph is a tree.

Every city has exactly one undirected path to city `0`.

There is no alternative route that can compensate for an incorrectly oriented edge.

Consequently, every edge must point toward the root after reorientation.

Each edge can be evaluated independently.

We simply count the edges pointing away from the root.

### **Q4. Can we solve this without a visited array?**

Yes.

Since the graph is a tree, we can track the parent node.

For every node, skip the neighbor equal to its parent.

This prevents traversing backward.

The iterative DFS solution above demonstrates this.

### **Q5. What if the graph contains cycles?**

The same solution cannot be directly applied.

With cycles, a city might have multiple possible paths to city `0`.

Reorienting one edge could affect the usefulness of other paths.

We would need to reconsider the graph structure and potentially formulate a different graph optimization problem.

### **Q6. Why is the answer always between 0 and n - 1?**

A tree with `n` vertices has exactly `n - 1` edges.

Every edge needs to be reversed at most once.

Therefore:

\\[ 0 \leq answer \leq n-1 \\]

### **Q7. Can we reverse all edges in one traversal without actually modifying the graph?**

Yes.

We only need to count the edges whose original directions point away from city `0`.

The reversal cost stored in the adjacency list captures that information.

There is no need to modify the original `connections` array.

### **Q8. What is the most important observation in this problem?**

Root the undirected tree at city `0`.

Every edge must point from child to parent.

Therefore, whenever we traverse from parent to child, if the original edge points in that same direction, increment the answer.

## **7. Final interview takeaway**

Remember this mental model:

```
Original directed graph
        |
        v
Build undirected adjacency list
with direction/reversal cost
        |
        v
Root the tree at city 0
        |
        v
Run DFS / BFS
        |
        v
For every parent -> child traversal:
        |
        +---- Original edge points parent -> child?
        |              |
        |              YES
        |              |
        |              v
        |        Increment answer
        |
        +---- Original edge points child -> parent?
                       |
                       v
                 No change needed
        |
        v
Return total reversals
```

**The one-line formula:**

\\[ \boxed{ \text{Answer} = \text{Number of edges pointing away from root } 0 } \\]

**The pattern to remember for future graph problems:**

Whenever a problem gives you a tree and asks you to make all nodes reach a particular root, consider:

1. Rooting the tree at the destination.
2. Understanding the required parent-child relationship.
3. Checking whether each edge already follows the required direction.
4. Using DFS or BFS to aggregate the answer.

This is a classic **Tree Traversal + Edge Direction Tracking** problem.
