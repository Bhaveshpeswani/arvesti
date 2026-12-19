# Demo checklist

Use a separate test database and fictional records

- [ ] Sign in under both roles in separate browsers and switch languages
- [ ] Submit a low reading, correct it, withdraw it and submit again
- [ ] Confirm approval locks the resident form and the history remains visible
- [ ] Record one message twice and check the second delivery cannot create another reading
- [ ] Approve CW12 at 132, HW12 at 90, CW14 at 215, E14 at 1820 and CW3 at 100
- [ ] Confirm the export has five manual readings and excludes remote meter E3
- [ ] Run the PostgreSQL workflow tests and review the [operating limits](OPERATIONS.md)
