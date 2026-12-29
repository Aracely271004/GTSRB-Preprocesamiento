"""Run from the evidence folder with Python 3.10+."""
import json,csv,statistics
from pathlib import Path

with open("performance.csv","w",newline="") as output:
    writer=csv.writer(output)
    writer.writerow(["run","stage_ms","mean","p50","p95"])
    for name in ["../android_092/normal","baseline/run","corrected/run","repeat/run"]:
        data=json.loads(Path(name+".json").read_text())
        data.pop("init_ms")
        rows=[row for scene in data.values() for row in scene]
        assert len(rows)==120
        for key in ("pre","det","post","cls","total"):
            t=sorted(row[key] for row in rows)
            writer.writerow([name,key,statistics.mean(t),statistics.median(t),t[113]])
