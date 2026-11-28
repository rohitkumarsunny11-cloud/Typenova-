import React, { useMemo } from 'react';

interface VirtualKeyboardProps {
  expectedChar?: string | null;
  lastPressedKey?: string | null;
  showFingerZones?: boolean;
  includeCodeKeys?: boolean;
  onInput: (input: string) => void;
}

const NUMBER_ROW = ['1', '2', '3', '4', '5', '6', '7', '8', '9', '0'];
const ROW_1 = ['q', 'w', 'e', 'r', 't', 'y', 'u', 'i', 'o', 'p'];
const ROW_2 = ['a', 's', 'd', 'f', 'g', 'h', 'j', 'k', 'l', ';'];
const ROW_3 = ['z', 'x', 'c', 'v', 'b', 'n', 'm', ',', '.', '/'];
const CODE_SYMBOL_ROW = ['(', ')', '[', ']', '{', '}', ':', '=', '"', "'", '_', '+', '-', '#'];

function getFingerZoneColor(key: string): string | undefined {
  const k = key.toLowerCase();
  if ('1qaz'.includes(k)) return '#f43f5e';
  if ('2wsx'.includes(k)) return '#f59e0b';
  if ('3edc'.includes(k)) return '#10b981';
  if ('45rtfgvb'.includes(k)) return '#00f0ff';
  if ('67yuhjnm'.includes(k)) return '#3b82f6';
  if ('8ik,'.includes(k)) return '#a855f7';
  if ('9ol.'.includes(k)) return '#ec4899';
  if ('0p;/'.includes(k)) return '#14b8a6';
  return undefined;
}

export const VirtualKeyboard: React.FC<VirtualKeyboardProps> = ({
  expectedChar = null,
  lastPressedKey = null,
  showFingerZones = true,
  includeCodeKeys = false,
  onInput
}) => {
  const normalizedExpected = useMemo(() => {
    if (!expectedChar) return null;
    if (expectedChar === ' ') return 'SPACE';
    if (expectedChar === '\n') return 'ENT';
    if (expectedChar === '\t') return 'TAB';
    return expectedChar.toLowerCase();
  }, [expectedChar]);

  const normalizedPressed = useMemo(() => {
    if (!lastPressedKey) return null;
    if (lastPressedKey === ' ') return 'SPACE';
    if (lastPressedKey === 'Enter' || lastPressedKey === '\n') return 'ENT';
    if (lastPressedKey === 'Backspace' || lastPressedKey === '\b') return 'BACK';
    if (lastPressedKey === 'Tab' || lastPressedKey === '\t') return 'TAB';
    return lastPressedKey.toLowerCase();
  }, [lastPressedKey]);

  const renderKey = (label: string, value: string, extraClass = '') => {
    const keyToken =
      value === ' ' ? 'SPACE' : value === '\n' ? 'ENT' : value === '\b' ? 'BACK' : value === '\t' ? 'TAB' : value.toLowerCase();
    const isExpected =
      normalizedExpected === keyToken || (expectedChar && expectedChar === value);
    const isPressed = normalizedPressed === keyToken;
    const zoneColor = showFingerZones ? getFingerZoneColor(label) : undefined;

    return (
      <button
        key={`${label}_${value}`}
        type="button"
        onMouseDown={(e) => e.preventDefault()}
        onClick={() => onInput(value)}
        className={`tn-kb-key ${extraClass} ${isExpected ? 'expected' : ''} ${isPressed ? 'pressed' : ''}`}
        style={
          zoneColor && !isExpected
            ? { borderBottomWidth: '2px', borderBottomColor: zoneColor }
            : undefined
        }
        aria-label={`Key ${label}`}
      >
        {label}
      </button>
    );
  };

  return (
    <div className="tn-keyboard" role="group" aria-label="Interactive virtual keyboard">
      {includeCodeKeys && (
        <div className="tn-kb-row">
          {CODE_SYMBOL_ROW.map((sym) => renderKey(sym, sym))}
        </div>
      )}

      {includeCodeKeys && (
        <div className="tn-kb-row">
          {NUMBER_ROW.map((num) => renderKey(num, num))}
        </div>
      )}

      <div className="tn-kb-row">
        {ROW_1.map((k) => renderKey(k.toUpperCase(), k))}
      </div>

      <div className="tn-kb-row">
        {ROW_2.map((k) => renderKey(k === ';' ? ';' : k.toUpperCase(), k))}
      </div>

      <div className="tn-kb-row">
        {includeCodeKeys && renderKey('TAB', '\t', 'wide')}
        {ROW_3.map((k) => renderKey(k.length === 1 && k >= 'a' && k <= 'z' ? k.toUpperCase() : k, k))}
        {renderKey('⌫', '\b', 'wide')}
      </div>

      <div className="tn-kb-row">
        {renderKey('SPACE', ' ', 'space')}
        {includeCodeKeys && renderKey('ENT ↵', '\n', 'wide')}
      </div>
    </div>
  );
};
