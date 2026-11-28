import React, { useMemo, useRef, useState } from 'react';
import { Keyboard, RotateCcw } from 'lucide-react';
import { TypingFontSize } from '../types/typenova';
import { VirtualKeyboard } from './VirtualKeyboard';

interface TypingAreaProps {
  targetText: string;
  typedText: string;
  isCodeMode?: boolean;
  fontSize?: TypingFontSize;
  showVirtualKeyboard?: boolean;
  showFingerZones?: boolean;
  disabled?: boolean;
  helperLabel?: string;
  onTypeChar: (ch: string) => void;
  onBackspace: () => void;
  onSmartTab?: () => void;
  onReset?: () => void;
}

const FONT_SIZE_MAP: Record<TypingFontSize, string> = {
  small: '0.94rem',
  medium: '1.08rem',
  large: '1.25rem'
};

export const TypingArea: React.FC<TypingAreaProps> = ({
  targetText,
  typedText,
  isCodeMode = false,
  fontSize = 'medium',
  showVirtualKeyboard = true,
  showFingerZones = true,
  disabled = false,
  helperLabel,
  onTypeChar,
  onBackspace,
  onSmartTab,
  onReset
}) => {
  const inputRef = useRef<HTMLTextAreaElement | null>(null);
  const [isFocused, setIsFocused] = useState(false);
  const [lastKey, setLastKey] = useState<string | null>(null);
  const [localShowKb, setLocalShowKb] = useState(showVirtualKeyboard);

  const expectedChar =
    typedText.length < targetText.length ? targetText[typedText.length] : null;

  const focusInput = () => {
    if (!disabled) {
      inputRef.current?.focus();
    }
  };

  const triggerFlash = (keyLabel: string) => {
    setLastKey(keyLabel);
    window.setTimeout(() => {
      setLastKey((prev) => (prev === keyLabel ? null : prev));
    }, 140);
  };

  const handleVirtualInput = (val: string) => {
    if (disabled) return;
    focusInput();
    triggerFlash(val);
    if (val === '\b') {
      onBackspace();
    } else if (val === '\t' && isCodeMode && onSmartTab) {
      onSmartTab();
    } else if (val === '\t') {
      onTypeChar(' ');
    } else {
      onTypeChar(val);
    }
  };

  const handleKeyDown = (e: React.KeyboardEvent<HTMLTextAreaElement>) => {
    if (disabled) return;
    if (e.ctrlKey || e.metaKey || e.altKey) return;

    if (e.key === 'Backspace') {
      e.preventDefault();
      triggerFlash('Backspace');
      onBackspace();
    } else if (e.key === 'Enter') {
      e.preventDefault();
      triggerFlash('Enter');
      if (isCodeMode) {
        onTypeChar('\n');
      }
    } else if (e.key === 'Tab') {
      e.preventDefault();
      triggerFlash('Tab');
      if (isCodeMode && onSmartTab) {
        onSmartTab();
      } else {
        onTypeChar(' ');
      }
    }
  };

  const handleSentinelChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    if (disabled) return;
    const raw = e.target.value;
    // Sentinel starts with a single space ' '
    if (raw.length === 0) {
      triggerFlash('Backspace');
      onBackspace();
      return;
    }
    if (raw.length === 2) {
      const added = raw.startsWith(' ') ? raw[1] : raw[0];
      if (added) {
        triggerFlash(added);
        onTypeChar(added);
      }
      return;
    }
    if (raw.length === 1 && raw !== ' ') {
      triggerFlash(raw);
      onTypeChar(raw);
    }
    // Lengths > 2 typically indicate paste attempts; ignore safely.
  };

  const renderedChars = useMemo(() => {
    const chars = Array.from(targetText);
    return chars.map((ch, idx) => {
      const typed = idx < typedText.length ? typedText[idx] : null;
      const isCursor = idx === typedText.length && !disabled;

      let cls = 'tn-char-untyped';
      if (typed !== null) {
        cls = typed === ch ? 'tn-char-correct' : 'tn-char-incorrect';
      } else if (isCursor) {
        cls = 'tn-char-cursor';
      }

      if (ch === '\n') {
        return (
          <React.Fragment key={idx}>
            <span
              className={cls}
              style={{
                opacity: typed === null && !isCursor ? 0.45 : 1,
                fontSize: '0.85em',
                padding: '0 2px'
              }}
            >
              ↵
            </span>
            {'\n'}
          </React.Fragment>
        );
      }

      const displayChar =
        typed !== null && typed !== ch && ch === ' '
          ? typed === '\n'
            ? '↵'
            : typed
          : isCodeMode && ch === ' ' && typed === null && !isCursor
            ? '·'
            : ch;

      return (
        <span key={idx} className={cls}>
          {displayChar}
        </span>
      );
    });
  }, [targetText, typedText, disabled, isCodeMode]);

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
      <div
        style={{
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'space-between',
          flexWrap: 'wrap',
          gap: 8
        }}
      >
        <div style={{ fontSize: '0.82rem', color: 'var(--text-muted)' }}>
          {helperLabel ??
            (isFocused
              ? 'Keyboard active — start typing cleanly.'
              : 'Tap the box below or press Device Keyboard to start typing.')}
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8, flexWrap: 'wrap' }}>
          {isCodeMode && onSmartTab && !disabled && (
            <button
              type="button"
              className="tn-chip"
              onClick={onSmartTab}
              title="Insert upcoming indentation spaces"
            >
              Indent (Tab)
            </button>
          )}
          <button
            type="button"
            className="tn-chip"
            onClick={focusInput}
            data-testid="focus_keyboard_btn"
          >
            <Keyboard size={14} /> Device Keyboard
          </button>
          <button
            type="button"
            className={`tn-chip ${localShowKb ? 'active' : ''}`}
            onClick={() => setLocalShowKb((v) => !v)}
          >
            {localShowKb ? 'Hide Keys' : 'Show Keys'}
          </button>
          {onReset && (
            <button
              type="button"
              className="tn-chip"
              onClick={() => {
                onReset();
                focusInput();
              }}
            >
              <RotateCcw size={14} /> Restart
            </button>
          )}
        </div>
      </div>

      <div
        role="textbox"
        aria-label="Typing area"
        tabIndex={0}
        onClick={focusInput}
        className={`tn-typing-box ${isCodeMode ? 'tn-mono' : ''}`}
        style={{
          fontSize: FONT_SIZE_MAP[fontSize],
          borderColor: isFocused ? 'var(--neon-cyan)' : 'var(--border-card)',
          boxShadow: isFocused
            ? '0 0 0 1px color-mix(in srgb, var(--neon-cyan) 40%, transparent)'
            : 'none'
        }}
      >
        {/* Hidden sentinel textarea for mobile Android IME + physical desktop keyboards */}
        <textarea
          ref={inputRef}
          value=" "
          onChange={handleSentinelChange}
          onKeyDown={handleKeyDown}
          onPaste={(e) => e.preventDefault()}
          onFocus={() => setIsFocused(true)}
          onBlur={() => setIsFocused(false)}
          autoCapitalize="none"
          autoComplete="off"
          autoCorrect="off"
          spellCheck={false}
          aria-label="Typing capture input"
          style={{
            position: 'absolute',
            inset: 0,
            width: '100%',
            height: '100%',
            opacity: 0,
            resize: 'none',
            border: 'none',
            padding: 0,
            margin: 0,
            pointerEvents: 'none',
            color: 'transparent',
            background: 'transparent',
            caretColor: 'transparent'
          }}
        />
        <div style={{ position: 'relative', zIndex: 1 }}>{renderedChars}</div>
      </div>

      {localShowKb && (
        <VirtualKeyboard
          expectedChar={expectedChar}
          lastPressedKey={lastKey}
          showFingerZones={showFingerZones}
          includeCodeKeys={isCodeMode}
          onInput={handleVirtualInput}
        />
      )}
    </div>
  );
};
