// mp3 소리 재생

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import javazoom.jl.decoder.JavaLayerException;

public class SoundPlayer {

	private static Thread loopThread;  // 지금 배경음악을 반복 재생 중인 스레드 (없으면 null)
	private static javazoom.jl.player.Player loopPlayer;  // 지금 재생 중인 배경음악 (정지할 때 close)
	private static String loopFileName;  // 지금 반복 재생 중인 배경음악 파일 이름 (없으면 null)
	private static Clip loopClip;  // 지금 재생 중인 wav 배경음악 (없으면 null)

	// 효과음을 한 번 재생
	// player.play()는 소리가 끝날 때까지 멈춰 있으므로, 화면이 멈추지 않게 별도 스레드에서 실행
	public static void play(String fileName) {
		File file = findFile(fileName);
		if (file == null) return;

		Thread soundThread = new Thread(() -> {
			try (FileInputStream input = new FileInputStream(file)) {
				javazoom.jl.player.Player player = new javazoom.jl.player.Player(input);
				try {
					player.play();
				} finally {
					player.close();
				}
			} catch (IOException | JavaLayerException e) {
				// 재생할 수 없으면 소리 없이 넘어감
			}
		});
		soundThread.setDaemon(true);  // 프로그램을 종료할 때 이 스레드가 종료를 막지 않게 함
		soundThread.start();
	}

	// 배경음악을 반복 재생
	// 같은 곡이 이미 재생 중이면 끊지 않고 그대로 둠
	// 다른 곡이 재생 중이면 그 곡을 끄고 새 곡을 바로 재생
	public static synchronized void loop(String fileName) {
		if ((loopThread != null || loopClip != null) && fileName.equals(loopFileName)) return;  // 같은 곡이 이미 재생 중
		stopLoop();  // 기존 곡 정지
		File file = findFile(fileName);
		if (file == null) return;
		if (fileName.toLowerCase().endsWith(".wav")) {  // .wav는 Clip으로 재생
			loopWav(file, fileName);
			return;
		}
		loopFileName = fileName;

		loopThread = new Thread(() -> {
			Thread me = Thread.currentThread();
			while (true) {
				try (FileInputStream input = new FileInputStream(file)) {
					javazoom.jl.player.Player player;
					synchronized (SoundPlayer.class) {
						if (loopThread != me) break;  // stopLoop()가 호출되었으면 반복 종료
						player = new javazoom.jl.player.Player(input);
						loopPlayer = player;  // stopLoop()에서 닫을 수 있게 저장
					}
					player.play();  // 곡이 끝나거나, stopLoop()에서 close()하면 반환됨
					player.close();
				} catch (IOException | JavaLayerException e) {
					// 재생할 수 없으면 반복을 멈춤 (stopLoop()로 강제로 닫은 경우는 이미 정리되어 있음)
					synchronized (SoundPlayer.class) {
						if (loopThread == me) {
							loopThread = null;
							loopFileName = null;
						}
					}
					break;
				}
			}
		});
		loopThread.setDaemon(true);  // 프로그램을 종료할 때 이 스레드가 종료를 막지 않게 함
		loopThread.start();
	}

	// 배경음악 정지
	public static synchronized void stopLoop() {
		loopThread = null;  // 반복 스레드에게 "더 이상 반복하지 말라"고 알림
		loopFileName = null;
		if (loopPlayer != null) {
			loopPlayer.close();  // 재생 중인 곡을 바로 끊음 → play()가 반환됨
			loopPlayer = null;
		}
		if (loopClip != null) {
			loopClip.close();  // .wav 배경음악 정지
			loopClip = null;
		}
	}

	// wav 배경음악을 반복 재생
	private static void loopWav(File file, String fileName) {
		try (AudioInputStream input = AudioSystem.getAudioInputStream(file)) {
			Clip clip = AudioSystem.getClip();
			clip.open(input);  // 소리 데이터를 모두 읽어 둠
			clip.loop(Clip.LOOP_CONTINUOUSLY);  // 끝나면 처음부터 계속 반복
			loopClip = clip;
			loopFileName = fileName;
		} catch (IOException | UnsupportedAudioFileException | LineUnavailableException e) {
			// 재생할 수 없으면 배경음악 없이 넘어감
		}
	}

	// music 폴더에서 소리 파일을 찾음 (없으면 null)
	private static File findFile(String fileName) {
		File file = new File("music/" + fileName);
		if (file.exists()) return file;
		return null;
	}
}
