package io.allswap.validator;

import com.intellij.openapi.actionSystem.AnAction;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.actionSystem.CommonDataKeys;
import com.intellij.openapi.editor.Editor;
import com.intellij.openapi.ui.Messages;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.regex.Pattern;

public class ValidateAddressAction extends AnAction {

    private record ChainSpec(String family, Pattern pattern, boolean memoSensitive) {}

    private static final Map<String, ChainSpec> SPECS = Map.of(
        "btc", new ChainSpec("Bitcoin", Pattern.compile("^(bc1[a-z0-9]{25,87}|[13][a-km-zA-HJ-NP-Z1-9]{25,34})$"), false),
        "eth", new ChainSpec("EVM", Pattern.compile("^0x[0-9a-fA-F]{40}$"), false),
        "sol", new ChainSpec("Solana", Pattern.compile("^[1-9A-HJ-NP-Za-km-z]{32,44}$"), false),
        "trx", new ChainSpec("TRON", Pattern.compile("^T[1-9A-HJ-NP-Za-km-z]{33}$"), false),
        "ton", new ChainSpec("TON", Pattern.compile("^(EQ|UQ)[A-Za-z0-9_-]{46}$"), true),
        "xrp", new ChainSpec("XRP Ledger", Pattern.compile("^r[1-9A-HJ-NP-Za-km-z]{24,34}$"), true),
        "atom", new ChainSpec("Cosmos", Pattern.compile("^cosmos1[a-z0-9]{38}$"), true),
        "xlm", new ChainSpec("Stellar", Pattern.compile("^G[A-Z2-7]{55}$"), true)
    );

    @Override
    public void actionPerformed(@NotNull AnActionEvent e) {
        Editor editor = e.getData(CommonDataKeys.EDITOR);
        String selected = editor != null ? editor.getSelectionModel().getSelectedText() : null;
        String input = selected != null ? selected.trim() : Messages.showInputDialog(
            e.getProject(),
            "Enter cryptocurrency address to validate:",
            "AllSwap Address Validator",
            Messages.getQuestionIcon()
        );
        if (input == null || input.isBlank()) {
            return;
        }
        String trimmed = input.trim();
        for (var entry : SPECS.entrySet()) {
            ChainSpec spec = entry.getValue();
            if (spec.pattern().matcher(trimmed).matches()) {
                String memoNote = spec.memoSensitive() ? " (Memo/Tag may be required)" : "";
                Messages.showInfoMessage(
                    e.getProject(),
                    "Valid " + spec.family() + " address" + memoNote + ".\nMore tools: https://allswap.io/tools/address-validator",
                    "AllSwap Address Validator"
                );
                return;
            }
        }
        Messages.showWarningDialog(
            e.getProject(),
            "Address did not match supported formats (BTC, EVM, SOL, TRX, TON, XRP, Cosmos, Stellar).",
            "AllSwap Address Validator"
        );
    }
}
