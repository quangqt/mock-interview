package com.mockinterview.service;

import com.mockinterview.constant.AppConstants;
import com.mockinterview.constant.LlmConstants;
import com.mockinterview.constant.MessageKeys;
import com.mockinterview.constant.PromptPaths;
import com.mockinterview.dto.ai.ConversationPrompt;
import com.mockinterview.dto.ai.ConversationSummaryPrompt;
import com.mockinterview.dto.ai.EvaluationPrompt;
import com.mockinterview.dto.ai.ReferenceAnswerPrompt;
import com.mockinterview.dto.ai.LanguageReviewPrompt;
import com.mockinterview.dto.ai.QuestionPrompt;
import com.mockinterview.dto.ai.ReadingPrompt;
import com.mockinterview.dto.ai.SentenceCheckPrompt;
import com.mockinterview.dto.response.NotebookItemResponse;
import com.mockinterview.entity.NotebookItem;
import com.mockinterview.entity.enums.EnglishLevel;
import com.mockinterview.dto.ai.SummaryPrompt;
import com.mockinterview.entity.PracticeSession;
import com.mockinterview.entity.PracticeTurn;
import com.mockinterview.entity.enums.LanguageCode;
import com.mockinterview.entity.enums.ProgrammingLanguage;
import com.mockinterview.entity.enums.PracticeMode;
import com.mockinterview.entity.enums.TurnStage;
import com.mockinterview.entity.json.SessionContext;
import com.mockinterview.i18n.MessageService;
import com.mockinterview.i18n.SupportedLocale;
import com.mockinterview.util.PromptResourceLoader;
import com.mockinterview.util.TextUtils;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.util.List;
import java.util.stream.Collectors;

/** Factory: builds LLM prompt inputs from the session aggregate. */
@ApplicationScoped
public class PromptFactory {

    @Inject
    QuestionBankService questionBank;

    @Inject
    MessageService messages;

    @Inject
    PromptResourceLoader resources;

    @Inject
    TranscriptFormatter transcriptFormatter;

    public QuestionPrompt question(PracticeSession s, TurnStage stage) {
        SessionContext c = s.getContext();
        return new QuestionPrompt(languageName(s.getLanguage()), translationLanguage(s), c.targetRole(),
                seniority(c), background(c), TextUtils.orEmpty(c.experienceNote()), transcriptFormatter.format(s),
                stage.name(), stageGuide(stage), languageFocus(c), s.getTurns().size() + 1, s.getTotalTurns());
    }

    public ConversationPrompt conversation(PracticeSession s) {
        return new ConversationPrompt(s.getContext().topic(), s.getLevel().name(), translationLanguage(s),
                transcriptFormatter.formatConversation(s), s.getTurns().size() + 1, s.getTotalTurns());
    }

    public LanguageReviewPrompt languageReview(PracticeSession s, PracticeTurn t) {
        String input = t.isSpoken() ? LlmConstants.INPUT_SPEECH : LlmConstants.INPUT_TYPED;
        return new LanguageReviewPrompt(situation(s), s.getLevel().name(), languageName(s.getFeedbackLanguage()),
                t.getAiMessage(), TextUtils.orEmpty(t.getAnswer()), input);
    }

    public EvaluationPrompt evaluation(PracticeSession s, PracticeTurn t) {
        SessionContext c = s.getContext();
        return new EvaluationPrompt(languageName(s.getLanguage()), translationLanguage(s),
                languageName(s.getFeedbackLanguage()), c.targetRole(), seniority(c), background(c), t.getAiMessage(),
                TextUtils.orEmpty(t.getAnswer()),
                TextUtils.isBlank(t.getReferencePoints()) ? LlmConstants.NO_REFERENCE_POINTS : t.getReferencePoints(),
                referenceAnswer(t),
                t.asksTheory() ? LlmConstants.QUESTION_KIND_THEORY : LlmConstants.QUESTION_KIND_OTHER);
    }

    public ReferenceAnswerPrompt referenceAnswer(PracticeSession s, PracticeTurn t) {
        SessionContext c = s.getContext();
        return new ReferenceAnswerPrompt(languageName(s.getLanguage()), languageName(s.getFeedbackLanguage()),
                c.targetRole(), seniority(c), languageFocus(c), t.getAiMessage());
    }

    /** The bank's answer, else the one the model wrote for this AI question, else none. */
    private String referenceAnswer(PracticeTurn t) {
        return questionBank.find(t.getBankQuestionId()).map(q -> q.answer().en())
                .orElse(TextUtils.isBlank(t.getReferenceAnswer()) ? LlmConstants.NO_REFERENCE_ANSWER : t.getReferenceAnswer());
    }

    public SummaryPrompt summary(PracticeSession s) {
        SessionContext c = s.getContext();
        return new SummaryPrompt(languageName(s.getLanguage()), c.targetRole(), seniority(c),
                transcriptFormatter.formatResults(s));
    }

    public ConversationSummaryPrompt conversationSummary(PracticeSession s) {
        return new ConversationSummaryPrompt(s.getContext().topic(), s.getLevel().name(),
                languageName(s.getFeedbackLanguage()), transcriptFormatter.formatConversationResults(s));
    }

    public SentenceCheckPrompt sentenceCheck(NotebookItem item, String sentence, boolean spoken, LanguageCode explanation) {
        String input = spoken ? LlmConstants.INPUT_SPEECH : LlmConstants.INPUT_TYPED;
        return new SentenceCheckPrompt(item.getText(), item.getType().name(), TextUtils.orEmpty(item.getMeaning()),
                sentence, input, languageName(explanation));
    }

    public ReadingPrompt reading(EnglishLevel level, List<NotebookItemResponse> items, LanguageCode explanation) {
        String lines = items.isEmpty() ? LlmConstants.NO_ITEMS : items.stream()
                .map(i -> String.format(LlmConstants.ITEM_LINE, i.text(), TextUtils.orEmpty(i.meaning())))
                .collect(Collectors.joining(AppConstants.NEW_LINE));
        return new ReadingPrompt(level.name(), lines, languageName(explanation));
    }

    private String situation(PracticeSession s) {
        SessionContext c = s.getContext();
        return s.getMode() == PracticeMode.DAILY_CONVERSATION
                ? String.format(LlmConstants.SITUATION_CONVERSATION, c.topic())
                : String.format(LlmConstants.SITUATION_INTERVIEW, seniority(c), c.targetRole());
    }

    /** CV text when there is one, otherwise the focus areas typed by the user (domain interview). */
    private String background(SessionContext c) {
        if (!TextUtils.isBlank(c.cvText())) {
            return c.cvText();
        }
        String focus = TextUtils.isBlank(c.focus()) ? LlmConstants.NOT_SPECIFIED : c.focus();
        return LlmConstants.NO_CV_BACKGROUND + focus;
    }

    private String languageFocus(SessionContext c) {
        ProgrammingLanguage language = c.programmingLanguage();
        if (language == null) {
            return LlmConstants.NO_LANGUAGE_FOCUS;
        }
        return String.format(LlmConstants.LANGUAGE_FOCUS, language.displayName(),
                String.join(", ", questionBank.bank(language).topics()));
    }

    private String seniority(SessionContext c) {
        return c.seniority() == null ? LlmConstants.NOT_SPECIFIED : c.seniority().name();
    }

    private String translationLanguage(PracticeSession s) {
        return s.isShowTranslation() ? languageName(s.getLanguage().counterpart()) : LlmConstants.NO_TRANSLATION;
    }

    /** Language names are sent to the model in English, whatever the UI locale. */
    private String languageName(LanguageCode code) {
        return messages.get(MessageKeys.LANGUAGE_NAME_PREFIX + code.name(), SupportedLocale.EN.locale());
    }

    private String stageGuide(TurnStage stage) {
        return resources.load(String.format(PromptPaths.STAGE_GUIDE_TEMPLATE, stage.name()));
    }
}
