CREATE TABLE IF NOT EXISTS expenses (
    id       INTEGER PRIMARY KEY AUTOINCREMENT,
    item     TEXT NOT NULL,
    category TEXT NOT NULL,
    amount   REAL NOT NULL CHECK (amount > 0),
    spent_on TEXT NOT NULL DEFAULT (date('now','localtime'))
);
