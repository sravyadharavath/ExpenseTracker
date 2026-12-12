import os
import sqlite3

if not os.path.exists("expenses.db"):
    raise SystemExit("No database yet. Run the Java app first.")

db = sqlite3.connect("expenses.db")
rows = db.execute(
    "SELECT category, COUNT(*), SUM(amount) FROM expenses "
    "GROUP BY category ORDER BY SUM(amount) DESC"
).fetchall()
db.close()

if not rows:
    raise SystemExit("No expenses yet.")

print(f"{'Category':<15}{'Count':>6}{'Total':>12}")
for category, count, total in rows:
    print(f"{category:<15}{count:>6}{total:>12.2f}")
print(f"\nGrand total: {sum(r[2] for r in rows):.2f}")
