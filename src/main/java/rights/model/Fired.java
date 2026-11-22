package rights.model;

/** One decision table row that was used for an answer, with the article it relies on. */
public record Fired(String table, String rowId, String article, String note) {
}
