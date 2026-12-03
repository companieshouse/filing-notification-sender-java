# filing-notification-sender-java
Notify users of the state of a transaction.

## Filing received recipients

By default, one `filing_received` email is sent per filing item to the transaction presenter (`presenter.user_id`).

Recipients are resolved per filing kind by `RecipientResolver` beans (see `received/recipient`). To notify extra
recipients for a filing kind, add a new `RecipientResolver` implementation.

| Filing kind                              | Recipients                                                              |
|------------------------------------------|-------------------------------------------------------------------------|
| `dissolution#ds01`, `dissolution#llds01` | Presenter, then every unique signatory (`officers[].user_id` in `item.data`) |
| Any other kind                           | Presenter only                                                          |

For dissolutions, this matches the legacy "application submitted" email, which goes to the applicant and all signatories.
The signatory user ids come from the dissolution-api `FilingData` DTO. Signatories without a `user_id` are skipped.
If `item.data` can't be read, only the presenter is emailed.

Each recipient gets a separate `message-send` request. If a later request fails, the whole message is retried, so
recipients may receive duplicate emails (see KAF-432). This has been accepted as preferable to dropping emails.
