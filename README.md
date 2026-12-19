# Arvesti

An apartment meter reading portal in English and Estonian

![A resident corrects a low reading and the manager approves eight cubic metres of usage](docs/reading.svg)

[Download the portfolio ZIP](https://github.com/Bhaveshpeswani/Bhaveshpeswani/archive/refs/heads/main.zip)

Extract the ZIP and open `portfolio.html` in a browser to try Arvesti

[Compare two monthly exports](tools/metercheck)

## Try both sides

| Resident | Manager |
| --- | --- |
| Enter 121 for cold water meter CW12 | See why the value needs review |
| Correct the reading to 132 | Approve the corrected value |
| Check that the reading is locked | Record a phone or SMS reading for another apartment |
| View earlier months | Export the month once all manual readings are approved |

Only the current month in Tallinn accepts changes  
A manager must give a reason for a correction or withdrawal  
The history survives a withdrawal and a later submission

## Run with Docker Compose

On Windows with Docker Desktop running, open PowerShell in the repository and run

```powershell
.\start.ps1
```

On other systems copy `.env.example` to `.env`, replace all three values with different random passwords of 12 to 70 characters and run

```sh
docker compose up --build
```

Open [Arvesti on port 8090](http://localhost:8090) and sign in as `resident@example.test` or `manager@example.test` with the corresponding local password

## Read the code

[Reading rules](src/main/java/ee/naidu/Readings.java) cover approval, duplicate entries and export

[Workflow tests](src/test/java/ee/naidu/WorkflowTest.java) use PostgreSQL and HTTP requests

[CSV tests](src/test/java/ee/naidu/ReadingExportTest.java) check incomplete months, quoted cells and exact decimal places

```sh
docker compose -p arvesti-tests -f compose.test.yaml up --abort-on-container-exit --exit-code-from test
docker compose -p arvesti-tests -f compose.test.yaml down
```

## Demo limits

The seed contains two fictional buildings with five manual meters and one remote meter  
The SMS inbox uses manual verification and has no connected phone number  
Historical exports use the current meter register and can change after corrections

[Setup and maintenance](OPERATIONS.md) covers configuration and the checks needed before real billing
