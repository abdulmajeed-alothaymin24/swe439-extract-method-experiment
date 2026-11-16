# Architecture and class inventory

Inventory pools conserve available/held/sold capacity per performance and ticket type. Reservations snapshot basket quantities. Checkout creates immutable orders and ticket price allocations, recorded in an append-only sales journal; individual ticket states gate admission and refunds. This is an in-memory journal, not a persistent or replayable event-sourcing platform.

The common God Class smell is part of subject selection. Each class below has a domain responsibility used by the application, its demonstration or tests. No shared generic application engine or renamed business implementation is used across the three projects.

| Regular class | Responsibility |
|---|---|
| `AdmissionScanner` | Performance/time/state admission gate |
| `Attendee` | Buyer identity, age and block status |
| `AttendeeRegistry` | Attendee uniqueness and lookup |
| `Basket` | Merged customer demand and quantity bound |
| `CapacityPool` | Conserved held/sold/available counters |
| `Event` | Announcement identity and cancellation state |
| `EventCatalog` | Events, performances, ticket types and price bands |
| `EventDemo` | Executable hold/checkout/refund/admission scenario |
| `InventoryLedger` | Atomic multi-pool hold validation and release |
| `Order` | Immutable paid sale and issued-ticket IDs |
| `OrderLine` | Purchased unit-price/fee snapshot |
| `PaymentRecord` | Local unique-reference tender record |
| `Performance` | Event occurrence, venue and start time |
| `PriceBand` | Base price/fee and sale window |
| `PricingBreakdown` | Order subtotal, discount, fees and total |
| `PromoCode` | Capped percentage discount and validity |
| `Refund` | Ticket refund amount, reason and time |
| `RefundPolicy` | Full/partial/cancellation refund rules |
| `Reservation` | Owned expiring hold snapshot and lifecycle |
| `ReservationItem` | Immutable type/quantity value |
| `SalesJournal` | Append-only order/payment/refund collection |
| `SalesReport` | Aggregate sales/refund/net-cash projection |
| `Section` | General-admission allocation boundary |
| `Ticket` | Per-ticket paid amount and admission/refund state |
| `TicketOffice` | Overloaded box-office coordinator |
| `TicketType` | Section allocation, age and order limits |
| `Venue` | Location and legal total capacity |

Additional production enums: `ReservationStatus`, `TicketStatus`.

All regular production classes are top-level concrete classes. The entry point counts as one regular class. Test and instrumentation code are outside the production measurement directory.
