# Metercheck

Compare two Arvesti exports before using readings for billing

## Run with Python 3.10 or newer

```sh
python metercheck.py november.csv december.csv
python -m unittest
```

The sample shows a water increase of 8.001 cubic metres and an electricity reading that went backwards

The second meter may have been replaced or someone may have entered the wrong number
The report flags it for review and leaves both files alone

## Reading the result

| Exit code | Meaning |
| --- | --- |
| 0 | Every meter matched with no decrease |
| 1 | Review a new or missing meter, a decrease or a change in type or unit |
| 2 | Fix the file format or month order before comparing |

The building, apartment and meter reference identify a meter together
A rename appears as a removal and an addition
Values use decimal arithmetic with up to three decimal places

Use fictional data for demonstrations
The JSON output includes the building and apartment from the source file
