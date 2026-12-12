package com.example.music;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.sound.midi.InvalidMidiDataException;
import javax.sound.midi.MetaMessage;
import javax.sound.midi.MidiEvent;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Sequence;
import javax.sound.midi.Sequencer;
import javax.sound.midi.ShortMessage;
import javax.sound.midi.Track;

/** Silverchainから呼び出される、音の記録と演奏処理。 */
final class MelodyActionImpl implements IMelodyAction {

    private static final int TICKS_PER_BEAT = 24;
    private static final int TICKS_PER_BAR = 4 * TICKS_PER_BEAT;
    // 終止和音以外は、次の音が始まる少し前に止める。
    private static final int NOTE_GAP_TICKS = 2;
    private static final int TEMPO_BPM = 132;
    private static final int MELODY_CHANNEL = 0;
    private static final int ACCOMPANIMENT_CHANNEL = 1;
    private static final int MELODY_VELOCITY = 90;
    private static final int ACCOMPANIMENT_VELOCITY = 55;

    private static final int[] D_MAJOR_TRIAD = {38, 45, 54};

    // カノン進行の各小節で鳴らす、メロディーより低い3和音。
    private static final int[][] CANON_CHORDS = {
        D_MAJOR_TRIAD,
        {45, 49, 52}, // A
        {47, 50, 54}, // Bm
        {42, 49, 57}, // F#m
        {43, 50, 59}, // G
        D_MAJOR_TRIAD,
        {43, 50, 59}, // G
        {45, 49, 52}  // A
    };

    // メソッドチェーンで選んだ音を、MIDIの音高で記録する。
    private final List<Integer> notes = new ArrayList<>();

    @Override
    public void D() {
        notes.add(62);
    }

    @Override
    public void FSharp() {
        notes.add(66);
    }

    @Override
    public void A() {
        notes.add(69);
    }

    @Override
    public void CSharp() {
        notes.add(61);
    }

    @Override
    public void E() {
        notes.add(64);
    }

    @Override
    public void B() {
        notes.add(71);
    }

    @Override
    public void G() {
        notes.add(67);
    }

    @Override
    public void play() {
        try {
            Sequence sequence = createSequence();

            try {
                playSequence(sequence);
            } catch (MidiUnavailableException e) {
                // 音声出力のない環境でも、作ったメロディーを保存できる。
                Path output = Path.of("target", "melody.mid");
                Files.createDirectories(output.getParent());
                MidiSystem.write(sequence, 1, output.toFile());
                System.out.println("MIDIの音声出力が利用できないため保存しました: " + output);
            }
        } catch (InvalidMidiDataException | IOException e) {
            throw new IllegalStateException("メロディーの作成に失敗しました。", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void playSequence(Sequence sequence)
            throws MidiUnavailableException, InvalidMidiDataException, InterruptedException {
        try (Sequencer sequencer = MidiSystem.getSequencer()) {
            sequencer.open();
            sequencer.setSequence(sequence);

            System.out.println(notes.size() + "音のメロディーを再生します。");
            sequencer.start();

            // 演奏が終わるまで待つ。
            while (sequencer.isRunning()) {
                Thread.sleep(50);
            }
        }
    }

    private Sequence createSequence() throws InvalidMidiDataException {
        Sequence sequence = new Sequence(Sequence.PPQ, TICKS_PER_BEAT);
        Track melodyTrack = sequence.createTrack();
        // BPMをMIDIファイルにも記録する（1拍あたりのマイクロ秒）。
        int tempo = 60_000_000 / TEMPO_BPM;
        byte[] tempoData = {(byte) (tempo >> 16), (byte) (tempo >> 8), (byte) tempo};
        melodyTrack.add(new MidiEvent(new MetaMessage(0x51, tempoData, tempoData.length), 0));

        long tick = 0;
        for (int note : notes) {
            long nextTick = tick + TICKS_PER_BEAT;
            addNote(melodyTrack, MELODY_CHANNEL, note, MELODY_VELOCITY,
                    tick, nextTick - NOTE_GAP_TICKS);
            tick = nextTick;
        }

        addAccompaniment(sequence.createTrack(), tick);
        return sequence;
    }

    private static void addAccompaniment(Track track, long melodyEndTick)
            throws InvalidMidiDataException {
        for (long startTick = 0; startTick < melodyEndTick; startTick += TICKS_PER_BAR) {
            int chordIndex = (int) (startTick / TICKS_PER_BAR % CANON_CHORDS.length);
            long endTick = Math.min(startTick + TICKS_PER_BAR, melodyEndTick);
            addChord(track, CANON_CHORDS[chordIndex], startTick, endTick - NOTE_GAP_TICKS);
        }

        if (melodyEndTick > 0) {
            addChord(track, D_MAJOR_TRIAD, melodyEndTick, melodyEndTick + TICKS_PER_BAR);
        }
    }

    private static void addChord(Track track, int[] chord, long startTick, long endTick)
            throws InvalidMidiDataException {
        for (int note : chord) {
            addNote(track, ACCOMPANIMENT_CHANNEL, note, ACCOMPANIMENT_VELOCITY, startTick, endTick);
        }
    }

    private static void addNote(Track track, int channel, int note, int velocity,
            long startTick, long endTick) throws InvalidMidiDataException {
        track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_ON, channel, note, velocity),
                startTick));
        track.add(new MidiEvent(new ShortMessage(ShortMessage.NOTE_OFF, channel, note, 0),
                endTick));
    }
}
