# EventHub domain scope

| Actor | Responsibilities                                                                                 |
|---|--------------------------------------------------------------------------------------------------|
| Organiser | Create event, publish show [hall, startTime,endTime].                                            |
| Attendee | Browse shows [filters: date, time, name], select show, reserve seats. Park vehicle.              |
| Venue operator | Create venues:halls:seats. Create:assg1.parkingLot. |

# EventHub domain out of scope
- Payments for event booking and parking.
- 
## Five invariants

| # | Rule                                                                        |
|---|-----------------------------------------------------------------------------|
| 1 | A seat can be booked by one person in a show.                               |
| 2 | One hall can host one show at a time(No overlapping shows).                 |
| 3 | Booked seat must be linked to physical seat of the hall linked to the show. | 
| 4 | A parking space cannot be allotted to one vehicle at a time.                | 
| 5 |                                                                             | 
