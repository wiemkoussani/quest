package com.africinvest.erp.dto.ai.openAi;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.util.List;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) representing a single message within a conversation
 * payload for the OpenAI Chat Completions API.
 * <p>
 * This class uses the **multi-modal format** where the {@code content} field is an
 * array of parts, allowing it to support both text-only conversations and requests
 * that include media like images or PDF documents.
 * </p>
 */
@Data
@NoArgsConstructor
public class MessageDto {
    /**
     * The role of the author of this message.
     * Common roles include:
     * <ul>
     * <li>{@code "system"}: for initial instructions that set the model's behavior.</li>
     * <li>{@code "user"}: for the user's prompt, which may include text and media parts.</li>
     * <li>{@code "assistant"}: for the model's response history.</li>
     * </ul>
     */
    private String role;

    /**
     * The content of the message itself.
     * <p>
     * In the multi-modal format, this field is a list where each element (a {@code ContentPartDto})
     * represents a different piece of data, such as a block of text or a reference to an image/file.
     * </p>
     */
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    private List<ContentPartDto> content;

    /**
     * Constructs a new {@code MessageDto} for a message containing one or more multi-modal parts.
     * <p>
     * This constructor is primarily used for user messages that include both a text prompt and
     * references to file data (e.g., PDFs, images) in the {@code content} list.
     * </p>
     *
     * @param role The role of the message's author (e.g., "user", "assistant").
     * @param content The list of content parts that compose the message.
     */
    public MessageDto(String role, List<ContentPartDto> content) {
        this.role = role;
        this.content = content;
    }


    public static MessageDto createMessageDtoForText(String role, String textContent){
        return new MessageDto(role, List.of(ContentPartDto.createTextForText(textContent)));

    }

    public static MessageDto createMessageDtoForFile(String role, String textContent){
        return new MessageDto(role, List.of(ContentPartDto.createTextForFile(textContent)));

    }
}