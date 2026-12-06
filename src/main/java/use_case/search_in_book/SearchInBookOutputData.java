package use_case.search_in_book;

import java.util.List;

/**
 * Where the text was found: every match (for highlighting) and the first few with surrounding text.
 *
 * @param matchStarts position of the first character of every match
 * @param matchLength every match is as long as the search text
 * @param snippets    the top matches with some text around them
 */
public record SearchInBookOutputData(List<Integer> matchStarts, int matchLength,
    List<String> snippets) {
}
