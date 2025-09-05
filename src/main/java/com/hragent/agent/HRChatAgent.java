package com.hragent.agent;

public class HRChatAgent {
    private IntentClassifier classifier;
    private QueryHandler queryHandler;
    private ActionHandler actionHandler;

    public HRChatAgent() {
        this.classifier = new IntentClassifier();
        this.queryHandler = new QueryHandler();
        this.actionHandler = new ActionHandler(new HRFunctionsImpl());
    }

    public String handleInput(String userInput) {
        try {
            if (classifier.isQuery(userInput)) {
                return queryHandler.answer(userInput);
            } else {
                return actionHandler.execute(userInput);
            }
        } catch (Exception e) {
            e.printStackTrace();
            return "Terjadi kesalahan saat memproses input.";
        }
    }
}
