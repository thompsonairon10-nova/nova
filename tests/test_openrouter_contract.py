"""Static wiring checks. Real Android encryption and chat still require device tests."""
from pathlib import Path
import unittest

AGENT = Path(__file__).resolve().parents[1] / 'project/src/com/nova/agent'


def source(name):
    return (AGENT / ('Nova' + name + '.kt')).read_text()


class OpenRouterContract(unittest.TestCase):
    def test_router_uses_phone_key_only_when_override_absent(self):
        s = source('Vault').split('fun plainKey(')[1].split('fun storeKey(')[0]
        self.assertIn('which == "nova-router" && storedKey(which).isEmpty()', s)
        self.assertIn('storedKey("openrouter").isNotEmpty()', s)
        self.assertIn('"openrouter" else which', s)
        self.assertIn('val v = storedKey(slot)', s)
        self.assertIn('v.startsWith(ENC_PREFIX)', s)

    def test_verify_before_write(self):
        s = source('Vault').split('fun storeKey(')[1].split('fun removeKey(')[0]
        self.assertLess(s.index('b.encryptSecret('), s.index('b.decryptSecret(out)'))
        self.assertLess(s.index('b.decryptSecret(out)'), s.index('put(field, out)'))

    def test_settings_key_control(self):
        s = source('SettingsPicker')
        self.assertIn('phoneRouterKeys(act, inner, refresh)', s)
        self.assertIn('control("openrouter", "OpenRouter")', s)
        self.assertIn('NovaVault.storeKey(slot, value)', s)
        self.assertIn('NovaVault.removeKey(slot)', s)
        self.assertNotIn('Keys are built in — just pick.', s)

    def test_password_not_redisplayed(self):
        s = source('SettingsPicker').split('private fun phoneRouterKeys(')[1].split('private fun providerPage(')[0]
        for flag in ['FLAG_SECURE','TYPE_TEXT_VARIATION_PASSWORD','isSaveEnabled = false',
                     'IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS','input.text.clear()']:
            self.assertIn(flag, s)
        for term in ['plainKey(', 'setText(', 'NovaJournal', 'println(']:
            self.assertNotIn(term, s)

    def test_sync_and_stream_missing_key(self):
        s = source('Brains')
        self.assertGreaterEqual(s.count('OPENROUTER_SETUP'), 5)
        self.assertIn('if (!routerCanRun()) return BrainReply("", emptyList(), OPENROUTER_SETUP)', s)
        self.assertNotIn('if (!routerCanRun()) return null', s)
        self.assertIn('if (key.isBlank()) return BrainReply("", emptyList(), OPENROUTER_SETUP)', s)

    def test_chat_handles_missing_credentials_before_generic_failure(self):
        s = source('Chat')
        self.assertLess(s.index('appendNovaWithSteps(ctx, NovaBrains.OPENROUTER_SETUP)'),
                        s.index('if (fallbackPath(ctx, userText, attachment, reply.error))'))

    def test_tool_only_or_stopped_reply_is_not_empty(self):
        s = source('Chat')
        self.assertIn('reply.text.isBlank() && reply.toolCalls.isEmpty() && !ctx.decidingStreamed && !ctx.stopRequested',s)
        self.assertIn('appendNovaWithSteps(ctx, NovaBrains.OPENROUTER_EMPTY)',s)


if __name__ == '__main__':
    unittest.main()
