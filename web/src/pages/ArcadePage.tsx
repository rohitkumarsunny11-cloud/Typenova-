import React, { useCallback, useEffect, useRef, useState } from 'react';
import { Gamepad2, Heart, Pause, Play, RotateCcw, Shield, Zap } from 'lucide-react';
import { MetricPill } from '../components/LogoAndCommon';
import { VirtualKeyboard } from '../components/VirtualKeyboard';
import { WORD_BANKS } from '../data/content';
import { ArcadeGameId, ArcadeHighScore, TestRecord, TypeNovaStorageState } from '../types/typenova';
import { computeAccuracy, computeNetWpm, soundEngine } from '../utils/typingMetrics';

interface ArcadePageProps {
  state: TypeNovaStorageState;
  onArcadeComplete: (
    scoreUpdate: ArcadeHighScore,
    record: TestRecord,
    xpEarned: number
  ) => void;
}

interface EnemyEntity {
  id: number;
  word: string;
  typedIndex: number;
  xRatio: number; // 0.1 to 0.9
  y: number;
  speed: number;
  kind: 'scout' | 'interceptor' | 'cruiser' | 'boss';
  color: string;
}

interface LaserBeam {
  x1: number;
  y1: number;
  x2: number;
  y2: number;
  life: number;
  color: string;
}

interface Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  life: number;
  color: string;
}

const GAME_MODES: Array<{
  id: ArcadeGameId;
  name: string;
  desc: string;
  accent: string;
}> = [
  {
    id: 'type_attack',
    name: 'Type Attack',
    desc: 'Classic starfighter defense with waves, Scout/Cruiser ships & Bosses',
    accent: 'var(--neon-cyan)'
  },
  {
    id: 'word_defender',
    name: 'Word Defender',
    desc: 'Orbital shield defense with balanced word cadence',
    accent: 'var(--electric-blue)'
  },
  {
    id: 'meteor_typing',
    name: 'Meteor Typing',
    desc: 'High-velocity falling academic & tech meteors',
    accent: 'var(--amber)'
  },
  {
    id: 'speed_challenge',
    name: 'Speed Challenge',
    desc: 'Rapid-fire spawns built for peak WPM sprints',
    accent: 'var(--electric-purple)'
  },
  {
    id: 'survival',
    name: 'Survival',
    desc: 'One shield — relentless escalating wave intensity',
    accent: 'var(--crimson)'
  }
];

export const ArcadePage: React.FC<ArcadePageProps> = ({ state, onArcadeComplete }) => {
  const [selectedMode, setSelectedMode] = useState<ArcadeGameId>('type_attack');
  const [phase, setPhase] = useState<'menu' | 'playing' | 'paused' | 'gameover'>('menu');
  const [showVirtualKeys, setShowVirtualKeys] = useState(state.settings.showVirtualKeyboard);
  const [hud, setHud] = useState({
    score: 0,
    wave: 1,
    lives: 3,
    combo: 0,
    wpm: 0,
    accuracy: 100,
    lockedWord: ''
  });

  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const mobileInputRef = useRef<HTMLInputElement | null>(null);

  const engineRef = useRef({
    enemies: [] as EnemyEntity[],
    lasers: [] as LaserBeam[],
    particles: [] as Particle[],
    lockedId: null as number | null,
    nextId: 1,
    score: 0,
    wave: 1,
    destroyedCount: 0,
    lives: 3,
    combo: 0,
    correctKeys: 0,
    totalKeys: 0,
    startedAt: 0,
    spawnAccumulator: 0
  });

  const savedGameOverRef = useRef(false);

  const pickWord = useCallback((mode: ArcadeGameId, wave: number): string => {
    const easy = WORD_BANKS['Easy Common'];
    const med = WORD_BANKS['Medium Everyday'];
    const adv = WORD_BANKS.Advanced;
    const acad = WORD_BANKS.Academic;
    let pool = med;
    if (mode === 'meteor_typing') {
      pool = wave >= 3 ? acad : adv;
    } else if (mode === 'speed_challenge') {
      pool = wave >= 2 ? med : easy;
    } else if (wave === 1) {
      pool = easy;
    } else if (wave >= 3) {
      pool = [...med, ...adv];
    }
    return pool[Math.floor(Math.random() * pool.length)];
  }, []);

  const spawnEnemy = useCallback(
    (mode: ArcadeGameId, wave: number) => {
      const eng = engineRef.current;
      const word = pickWord(mode, wave);
      const isBoss = wave % 3 === 0 && eng.destroyedCount > 0 && eng.destroyedCount % 8 === 0;
      const kind: EnemyEntity['kind'] = isBoss
        ? 'boss'
        : word.length >= 9
          ? 'cruiser'
          : mode === 'speed_challenge' || word.length <= 4
            ? 'interceptor'
            : 'scout';

      const baseSpeed =
        mode === 'speed_challenge'
          ? 44
          : mode === 'meteor_typing'
            ? 40
            : mode === 'survival'
              ? 42
              : 32;

      const colorMap: Record<EnemyEntity['kind'], string> = {
        scout: '#00f0ff',
        interceptor: '#a855f7',
        cruiser: '#3b82f6',
        boss: '#f59e0b'
      };

      eng.enemies.push({
        id: eng.nextId++,
        word: isBoss ? `${word}${pickWord(mode, wave).slice(0, 3)}` : word,
        typedIndex: 0,
        xRatio: 0.14 + Math.random() * 0.72,
        y: 26,
        speed: baseSpeed + wave * 5 + (kind === 'interceptor' ? 8 : 0),
        kind,
        color: colorMap[kind]
      });
    },
    [pickWord]
  );

  const syncHud = useCallback(() => {
    const eng = engineRef.current;
    const elapsed = Math.max(1000, Date.now() - (eng.startedAt || Date.now()));
    const locked = eng.enemies.find((e) => e.id === eng.lockedId);
    setHud({
      score: eng.score,
      wave: eng.wave,
      lives: eng.lives,
      combo: eng.combo,
      wpm: computeNetWpm(eng.correctKeys, Math.max(0, eng.totalKeys - eng.correctKeys), elapsed),
      accuracy: Math.round(computeAccuracy(eng.correctKeys, eng.totalKeys)),
      lockedWord: locked ? locked.word.slice(locked.typedIndex) : ''
    });
  }, []);

  const startGame = useCallback(
    (mode: ArcadeGameId = selectedMode) => {
      savedGameOverRef.current = false;
      const startLives = mode === 'survival' ? 1 : 3;
      engineRef.current = {
        enemies: [],
        lasers: [],
        particles: [],
        lockedId: null,
        nextId: 1,
        score: 0,
        wave: 1,
        destroyedCount: 0,
        lives: startLives,
        combo: 0,
        correctKeys: 0,
        totalKeys: 0,
        startedAt: Date.now(),
        spawnAccumulator: 0
      };
      spawnEnemy(mode, 1);
      spawnEnemy(mode, 1);
      setPhase('playing');
      syncHud();
      mobileInputRef.current?.focus();
    },
    [selectedMode, spawnEnemy, syncHud]
  );

  const handleCharacter = useCallback(
    (rawChar: string) => {
      if (phase !== 'playing') return;
      const ch = rawChar.toLowerCase();
      if (!/^[a-z0-9-]$/.test(ch)) return;

      const eng = engineRef.current;
      const canvas = canvasRef.current;
      const w = canvas ? canvas.clientWidth : 400;
      const h = canvas ? canvas.clientHeight : 360;

      eng.totalKeys += 1;

      let target =
        eng.lockedId !== null
          ? eng.enemies.find((e) => e.id === eng.lockedId)
          : undefined;

      if (!target) {
        const candidates = eng.enemies
          .filter((e) => e.word[0]?.toLowerCase() === ch)
          .sort((a, b) => b.y - a.y);
        target = candidates[0];
        if (target) {
          eng.lockedId = target.id;
        }
      }

      if (target && target.word[target.typedIndex]?.toLowerCase() === ch) {
        target.typedIndex += 1;
        eng.correctKeys += 1;
        eng.combo += 1;
        eng.score += 10 + Math.min(25, eng.combo);
        soundEngine.playLaser();

        eng.lasers.push({
          x1: w / 2,
          y1: h - 26,
          x2: target.xRatio * w,
          y2: target.y,
          life: 1,
          color: target.color
        });

        if (target.typedIndex >= target.word.length) {
          eng.destroyedCount += 1;
          eng.score += target.kind === 'boss' ? 140 : 45;
          eng.wave = Math.floor(eng.destroyedCount / 6) + 1;
          soundEngine.playExplosion();
          for (let i = 0; i < 12; i++) {
            const angle = (Math.PI * 2 * i) / 12;
            const mag = 45 + Math.random() * 80;
            eng.particles.push({
              x: target.xRatio * w,
              y: target.y,
              vx: Math.cos(angle) * mag,
              vy: Math.sin(angle) * mag,
              life: 1,
              color: target.color
            });
          }
          eng.enemies = eng.enemies.filter((e) => e.id !== target!.id);
          eng.lockedId = null;
          if (eng.enemies.length === 0) {
            spawnEnemy(selectedMode, eng.wave);
          }
        }
      } else {
        eng.combo = 0;
        soundEngine.playError();
      }
      syncHud();
    },
    [phase, selectedMode, spawnEnemy, syncHud]
  );

  // Physical keyboard listener while active
  useEffect(() => {
    if (phase !== 'playing') return;
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.ctrlKey || e.metaKey || e.altKey) return;
      if (e.key === 'Escape') {
        setPhase('paused');
        return;
      }
      if (e.key.length === 1 && /^[a-z0-9-]$/i.test(e.key)) {
        // Avoid double fire if mobile input has focus and handles onChange
        if (document.activeElement === mobileInputRef.current) return;
        e.preventDefault();
        handleCharacter(e.key);
      }
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [phase, handleCharacter]);

  // Game Over persistence hook
  useEffect(() => {
    if (phase !== 'gameover' || savedGameOverRef.current) return;
    savedGameOverRef.current = true;

    const eng = engineRef.current;
    const elapsedSec = Math.max(5, Math.round((Date.now() - eng.startedAt) / 1000));
    const wpm = computeNetWpm(
      eng.correctKeys,
      Math.max(0, eng.totalKeys - eng.correctKeys),
      elapsedSec * 1000
    );
    const acc = computeAccuracy(eng.correctKeys, eng.totalKeys);
    const modeInfo = GAME_MODES.find((g) => g.id === selectedMode)!;

    const prev = state.arcadeScores[selectedMode];
    const scoreUpdate: ArcadeHighScore = {
      gameId: selectedMode,
      highScore: Math.max(prev?.highScore ?? 0, eng.score),
      bestWave: Math.max(prev?.bestWave ?? 1, eng.wave),
      bestWpm: Math.max(prev?.bestWpm ?? 0, wpm),
      gamesPlayed: (prev?.gamesPlayed ?? 0) + 1
    };

    const record: TestRecord = {
      id: `arcade_${Date.now()}_${Math.random().toString(36).slice(2, 6)}`,
      mode: 'Arcade',
      subMode: `${modeInfo.name} • W${eng.wave}`,
      grossWpm: wpm,
      netWpm: wpm,
      accuracy: acc,
      errors: Math.max(0, eng.totalKeys - eng.correctKeys),
      wordsTyped: eng.destroyedCount,
      durationSeconds: elapsedSec,
      timestampMillis: Date.now()
    };

    onArcadeComplete(scoreUpdate, record, Math.max(25, Math.round(eng.score / 18)));
  }, [phase, selectedMode, state.arcadeScores, onArcadeComplete]);

  // HTML5 Canvas Animation Loop
  useEffect(() => {
    if (phase !== 'playing') return;
    let rafId = 0;
    let lastTime = performance.now();
    let hudTick = 0;

    const renderFrame = (now: number) => {
      const dt = Math.min(0.05, (now - lastTime) / 1000);
      lastTime = now;
      const canvas = canvasRef.current;
      if (!canvas) {
        rafId = requestAnimationFrame(renderFrame);
        return;
      }

      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const cssW = canvas.clientWidth || 400;
      const cssH = canvas.clientHeight || 360;
      if (canvas.width !== Math.round(cssW * dpr) || canvas.height !== Math.round(cssH * dpr)) {
        canvas.width = Math.round(cssW * dpr);
        canvas.height = Math.round(cssH * dpr);
      }

      const ctx = canvas.getContext('2d');
      if (!ctx) return;

      ctx.save();
      ctx.scale(dpr, dpr);

      const eng = engineRef.current;
      // Spawn pacing
      eng.spawnAccumulator += dt;
      const spawnInterval = Math.max(0.85, 2.35 - eng.wave * 0.16);
      if (eng.spawnAccumulator >= spawnInterval && eng.enemies.length < 7) {
        eng.spawnAccumulator = 0;
        spawnEnemy(selectedMode, eng.wave);
      }

      // Move enemies & check shield breach
      const survivorList: EnemyEntity[] = [];
      for (const enemy of eng.enemies) {
        enemy.y += enemy.speed * dt;
        if (enemy.y >= cssH - 36) {
          eng.lives -= 1;
          eng.combo = 0;
          if (eng.lockedId === enemy.id) eng.lockedId = null;
          soundEngine.playExplosion();
        } else {
          survivorList.push(enemy);
        }
      }
      eng.enemies = survivorList;

      if (eng.lives <= 0) {
        eng.lives = 0;
        syncHud();
        setPhase('gameover');
        ctx.restore();
        return;
      }

      // Update lasers & particles
      eng.lasers = eng.lasers
        .map((l) => ({ ...l, life: l.life - dt * 5 }))
        .filter((l) => l.life > 0);
      eng.particles = eng.particles
        .map((p) => ({
          ...p,
          x: p.x + p.vx * dt,
          y: p.y + p.vy * dt,
          life: p.life - dt * 2.4
        }))
        .filter((p) => p.life > 0);

      // Background void + subtle star grid
      ctx.fillStyle = '#050814';
      ctx.fillRect(0, 0, cssW, cssH);
      ctx.strokeStyle = 'rgba(0, 240, 255, 0.08)';
      ctx.lineWidth = 1;
      for (let gx = 40; gx < cssW; gx += 48) {
        ctx.beginPath();
        ctx.moveTo(gx, 0);
        ctx.lineTo(gx, cssH);
        ctx.stroke();
      }

      // Lasers
      for (const l of eng.lasers) {
        ctx.strokeStyle = l.color;
        ctx.globalAlpha = Math.max(0, l.life);
        ctx.lineWidth = 2.5;
        ctx.beginPath();
        ctx.moveTo(l.x1, l.y1);
        ctx.lineTo(l.x2, l.y2);
        ctx.stroke();
      }
      ctx.globalAlpha = 1;

      // Particles
      for (const p of eng.particles) {
        ctx.fillStyle = p.color;
        ctx.globalAlpha = Math.max(0, p.life);
        ctx.beginPath();
        ctx.arc(p.x, p.y, 2.8, 0, Math.PI * 2);
        ctx.fill();
      }
      ctx.globalAlpha = 1;

      // Enemies
      ctx.font = '700 13px "JetBrains Mono", monospace';
      ctx.textBaseline = 'middle';
      for (const enemy of eng.enemies) {
        const cx = enemy.xRatio * cssW;
        const cy = enemy.y;
        const isLocked = eng.lockedId === enemy.id;
        const boxW = Math.max(66, enemy.word.length * 9 + 18);
        const clampedX = Math.max(boxW / 2 + 8, Math.min(cssW - boxW / 2 - 8, cx));

        // Enemy ship diamond
        ctx.fillStyle = enemy.color;
        ctx.beginPath();
        ctx.moveTo(clampedX, cy + 16);
        ctx.lineTo(clampedX - 10, cy + 5);
        ctx.lineTo(clampedX + 10, cy + 5);
        ctx.closePath();
        ctx.fill();

        // Word pill
        ctx.fillStyle = isLocked ? 'rgba(13, 20, 40, 0.96)' : 'rgba(9, 14, 30, 0.88)';
        ctx.strokeStyle = isLocked ? '#00f0ff' : enemy.color;
        ctx.lineWidth = isLocked ? 2 : 1;
        ctx.beginPath();
        ctx.roundRect(clampedX - boxW / 2, cy - 16, boxW, 22, 7);
        ctx.fill();
        ctx.stroke();

        const typedPart = enemy.word.slice(0, enemy.typedIndex);
        const remPart = enemy.word.slice(enemy.typedIndex);
        const totalTextW = ctx.measureText(enemy.word).width;
        const startX = clampedX - totalTextW / 2;

        ctx.textAlign = 'left';
        if (typedPart) {
          ctx.fillStyle = '#10b981';
          ctx.fillText(typedPart, startX, cy - 5);
        }
        const typedW = ctx.measureText(typedPart).width;
        ctx.fillStyle = isLocked ? '#00f0ff' : '#f1f5f9';
        ctx.fillText(remPart, startX + typedW, cy - 5);
      }

      // Player Starfighter at bottom center
      const px = cssW / 2;
      const py = cssH - 18;
      ctx.fillStyle = '#00f0ff';
      ctx.beginPath();
      ctx.moveTo(px, py - 14);
      ctx.lineTo(px - 14, py + 8);
      ctx.lineTo(px, py + 3);
      ctx.lineTo(px + 14, py + 8);
      ctx.closePath();
      ctx.fill();

      // Shield perimeter line
      ctx.strokeStyle = 'rgba(0, 240, 255, 0.45)';
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(12, cssH - 34);
      ctx.lineTo(cssW - 12, cssH - 34);
      ctx.stroke();

      ctx.restore();

      hudTick += dt;
      if (hudTick > 0.25) {
        hudTick = 0;
        syncHud();
      }
      rafId = requestAnimationFrame(renderFrame);
    };

    rafId = requestAnimationFrame(renderFrame);
    return () => cancelAnimationFrame(rafId);
  }, [phase, selectedMode, spawnEnemy, syncHud]);

  const activeInfo = GAME_MODES.find((g) => g.id === selectedMode)!;

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 14 }}>
      <div className="tn-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 10 }}>
          <div>
            <h1 className="tn-display" style={{ margin: 0, fontSize: '1.3rem' }}>
              Arcade Hub • {activeInfo.name}
            </h1>
            <div style={{ fontSize: '0.84rem', color: 'var(--text-muted)' }}>
              {activeInfo.desc}
            </div>
          </div>

          <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
            {phase === 'playing' && (
              <button type="button" className="tn-btn tn-btn-outline" onClick={() => setPhase('paused')}>
                <Pause size={16} /> Pause
              </button>
            )}
            {phase === 'paused' && (
              <button type="button" className="tn-btn tn-btn-primary" onClick={() => setPhase('playing')}>
                <Play size={16} /> Resume
              </button>
            )}
            <button
              type="button"
              className="tn-btn tn-btn-primary"
              onClick={() => startGame(selectedMode)}
            >
              <Play size={16} /> {phase === 'menu' ? 'Launch Mission' : 'Restart'}
            </button>
          </div>
        </div>

        {/* Game Selector Chips */}
        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap', marginTop: 12 }}>
          {GAME_MODES.map((g) => {
            const best = state.arcadeScores[g.id]?.highScore ?? 0;
            return (
              <button
                key={g.id}
                type="button"
                className={`tn-chip ${selectedMode === g.id ? 'active' : ''}`}
                disabled={phase === 'playing'}
                onClick={() => {
                  setSelectedMode(g.id);
                  setPhase('menu');
                }}
              >
                <Gamepad2 size={14} /> {g.name} ({best})
              </button>
            );
          })}
        </div>
      </div>

      {/* Live Arcade HUD */}
      <div className="tn-metrics-row">
        <MetricPill label="Score" value={hud.score} accent="var(--neon-cyan)" />
        <MetricPill label="Wave" value={hud.wave} accent="var(--electric-purple)" />
        <MetricPill label="Shields" value={`${'♥'.repeat(hud.lives) || '0'}`} accent="var(--crimson)" />
      </div>

      {/* Canvas Arena */}
      <div className="tn-card" style={{ padding: 10 }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: 8, flexWrap: 'wrap', gap: 8 }}>
          <div style={{ display: 'flex', gap: 8, alignItems: 'center', fontSize: '0.82rem', color: 'var(--text-muted)' }}>
            <span><Zap size={14} style={{ verticalAlign: 'middle' }} /> Combo x{hud.combo}</span>
            <span>• Net WPM: {hud.wpm}</span>
            <span>• Acc: {hud.accuracy}%</span>
            {hud.lockedWord && (
              <span style={{ color: 'var(--neon-cyan)', fontWeight: 700 }}>
                Target: {hud.lockedWord}
              </span>
            )}
          </div>
          <div style={{ display: 'flex', gap: 8 }}>
            <button
              type="button"
              className="tn-chip"
              onClick={() => mobileInputRef.current?.focus()}
            >
              Device Keyboard
            </button>
            <button
              type="button"
              className={`tn-chip ${showVirtualKeys ? 'active' : ''}`}
              onClick={() => setShowVirtualKeys((v) => !v)}
            >
              {showVirtualKeys ? 'Hide Keys' : 'Show Keys'}
            </button>
          </div>
        </div>

        <div
          style={{
            position: 'relative',
            width: '100%',
            height: 360,
            borderRadius: 14,
            overflow: 'hidden',
            border: '1px solid var(--border-card)',
            background: '#050814'
          }}
          onClick={() => {
            if (phase === 'playing') mobileInputRef.current?.focus();
          }}
        >
          <canvas
            ref={canvasRef}
            style={{ width: '100%', height: '100%', display: 'block' }}
          />

          {/* Mobile keyboard capture input */}
          <input
            ref={mobileInputRef}
            type="text"
            value=" "
            onChange={(e) => {
              const val = e.target.value;
              if (val.length > 1) {
                const last = val[val.length - 1];
                if (last) handleCharacter(last);
              }
            }}
            autoCapitalize="none"
            autoComplete="off"
            autoCorrect="off"
            aria-label="Arcade word input"
            style={{
              position: 'absolute',
              bottom: 0,
              left: 0,
              width: 1,
              height: 1,
              opacity: 0,
              border: 'none'
            }}
          />

          {phase === 'menu' && (
            <div
              style={{
                position: 'absolute',
                inset: 0,
                background: 'rgba(5, 8, 20, 0.82)',
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                padding: 20,
                textAlign: 'center',
                gap: 12
              }}
            >
              <Shield size={40} color="var(--neon-cyan)" />
              <div className="tn-display" style={{ fontSize: '1.35rem', fontWeight: 700, color: '#f1f5f9' }}>
                {activeInfo.name}
              </div>
              <div style={{ maxWidth: 420, fontSize: '0.88rem', color: '#94a3b8' }}>
                Type incoming enemy words before they cross your orbital shield line. Physical keyboard and touch keys both work seamlessly.
              </div>
              <button
                type="button"
                className="tn-btn tn-btn-primary"
                onClick={() => startGame(selectedMode)}
              >
                <Play size={16} /> Start {activeInfo.name}
              </button>
            </div>
          )}

          {phase === 'paused' && (
            <div
              style={{
                position: 'absolute',
                inset: 0,
                background: 'rgba(5, 8, 20, 0.85)',
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                gap: 12
              }}
            >
              <div className="tn-display" style={{ fontSize: '1.3rem', color: '#f1f5f9' }}>
                Mission Paused
              </div>
              <button
                type="button"
                className="tn-btn tn-btn-primary"
                onClick={() => setPhase('playing')}
              >
                <Play size={16} /> Resume
              </button>
            </div>
          )}

          {phase === 'gameover' && (
            <div
              style={{
                position: 'absolute',
                inset: 0,
                background: 'rgba(5, 8, 20, 0.88)',
                display: 'flex',
                flexDirection: 'column',
                alignItems: 'center',
                justifyContent: 'center',
                padding: 20,
                textAlign: 'center',
                gap: 10
              }}
            >
              <Heart size={36} color="var(--crimson)" />
              <div className="tn-display" style={{ fontSize: '1.4rem', color: '#f1f5f9', fontWeight: 700 }}>
                Shields Depleted — Final Score: {hud.score}
              </div>
              <div style={{ fontSize: '0.88rem', color: '#94a3b8' }}>
                Wave {hud.wave} • {hud.wpm} Net WPM • {hud.accuracy}% Accuracy
              </div>
              <button
                type="button"
                className="tn-btn tn-btn-primary"
                onClick={() => startGame(selectedMode)}
              >
                <RotateCcw size={16} /> Play Again
              </button>
            </div>
          )}
        </div>

        {showVirtualKeys && (
          <div style={{ marginTop: 10 }}>
            <VirtualKeyboard
              expectedChar={hud.lockedWord[0] ?? null}
              showFingerZones={state.settings.showFingerZones}
              onInput={(v) => {
                if (v.length === 1 && /^[a-z0-9-]$/i.test(v)) {
                  handleCharacter(v);
                }
              }}
            />
          </div>
        )}
      </div>
    </div>
  );
};
