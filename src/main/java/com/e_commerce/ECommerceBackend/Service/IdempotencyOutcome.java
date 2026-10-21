package com.e_commerce.ECommerceBackend.Service;

public record IdempotencyOutcome(State state, String cachedResponse) {

    public enum State {
        /** First time this key has been seen. Go do the work. */
        NEW,
        /** The work finished earlier. Replay the stored response verbatim. */
        COMPLETED,
        /** Another thread holds this key right now. Tell the client to retry shortly. */
        IN_PROGRESS,
        /** Same key, different request body. The client has a bug — refuse. */
        CONFLICT,
        /** Previous attempt failed or was abandoned. Safe to try again. */
        RETRY
    }

    public static IdempotencyOutcome of(State state) {
        return new IdempotencyOutcome(state, null);
    }

    public static IdempotencyOutcome completed(String response) {
        return new IdempotencyOutcome(State.COMPLETED, response);
    }
}
