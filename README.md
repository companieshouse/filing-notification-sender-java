# filing-notification-sender-java
Notify users of the state of a transaction.

## Filing received recipients

By default, one `filing_received` email is sent per filing item to the transaction presenter (`presenter.user_id`).

To notify additional recipients for a filing kind, add a new `RecipientResolver` implementation.
A separate `message-send` request for each recipient is sent. If a later request fails while processing,
the whole message is retried, so recipients may receive duplicate emails.
In some cases this is preferable to potentially dropping emails.
