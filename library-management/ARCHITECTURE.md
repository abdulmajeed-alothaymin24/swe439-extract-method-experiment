# Architecture and class inventory

A circulation-desk transaction script coordinates specialized in-memory registers. Loans retain their borrowing policy; title-level FIFO reservations and a separate financial ledger control borrowing. Physical copies have their own inventory state.

The common God Class smell is part of subject selection. Each class below has a domain responsibility used by the application, its demonstration or tests. No shared generic application engine or renamed business implementation is used across the three projects.

| Regular class | Responsibility |
|---|---|
| `AcquisitionRequest` | Quantity, cost and approval state |
| `Author` | Searchable author identity |
| `Book` | Title/ISBN metadata and catalogue matching |
| `BookCopy` | Physical-copy circulation and withdrawal state |
| `ContactDetails` | Validated mutable member contact |
| `Fine` | Per-loan penalty charge |
| `FineLedger` | Charges, balances and payment allocation |
| `Inventory` | Unique ISBN/barcode catalogue and stock |
| `LibraryDemo` | Executable end-to-end circulation scenario |
| `LibraryDesk` | Overloaded desk workflow coordinator |
| `LibraryReport` | Circulation and collection summary |
| `Loan` | Loan dates, closure and renewal lifecycle |
| `LoanReceipt` | Immutable return/penalty receipt |
| `LoanRegister` | Loan identity and open-loan queries |
| `Member` | Membership eligibility and expiry |
| `MemberRegistry` | Member identity lookup and uniqueness |
| `MembershipPolicy` | Immutable loan and fine rules |
| `NotificationOutbox` | Idempotent in-memory notification collection |
| `OverdueNotice` | Addressed reminder content |
| `Payment` | Positive dated member payment |
| `Publisher` | Publication provenance and citation metadata |
| `Reservation` | Title-hold ownership and lifecycle |
| `ReservationQueue` | FIFO active title reservations |
| `ShelfLocation` | Validated aisle/shelf location |
| `StockAudit` | Missing and unexpected barcode reconciliation |
| `Supplier` | Acquisition category capability |

Additional production enums: none.

All regular production classes are top-level concrete classes. The entry point counts as one regular class. Test and instrumentation code are outside the production measurement directory.
