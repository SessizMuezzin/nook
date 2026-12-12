package edu.cbu.swe.nook.web;

/** Optional body of a cancel request. NOOK-18: staff cancelling someone else's booking give a reason. */
public record CancelRequest(String reason) {
}
