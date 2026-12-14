// MP3 소리를 재생하는 클래스 (JLayer 라이브러리 사용)
// - play(): 효과음을 한 번 재생 (예: 주사위 소리)
// - loop(): 배경음악을 반복 재생 (다른 곡이 재생 중이면 끄고 바꿈), stopLoop()로 정지
//   .wav 배경음악은 JLayer가 재생하지 못하므로 자바 기본 기능(javax.sound.sampled의 Clip)으로 재생
//
// 주의: 이 프로젝트에는 게임 플레이어를 뜻하는 Player 클래스가 이미 있으므로,
//       JLayer의 Player는 import하지 않고 javazoom.jl.player.Player라는 전체 이름으로 사용한다.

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
	private static Clip loopClip;  // 지금 재생 중인 .wav 배경음악 (없으면 null)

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
				e.printStackTrace();
			}
		});
		soundThread.setDaemon(true);  // 프로그램을 종료할 때 이 스레드가 종료를 막지 않게 함
		soundThread.start();
	}

	// 배경음악을 반복 재생
	// - 같은 곡이 이미 재생 중이면 끊지 않고 그대로 둠 (예: 타이틀 → 리더보드)
	// - 다른 곡이 재생 중이면 그 곡을 끄고 새 곡을 바로 재생 (음악이 겹치지 않음)
	// JLayer에는 반복 기능이 없으므로, 곡이 끝날 때마다 새 Player를 만들어 처음부터 다시 재생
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
					// stopLoop()로 강제로 닫아서 생긴 오류는 무시하고, 그 외의 오류만 출력
					synchronized (SoundPlayer.class) {
						if (loopThread == me) {
							e.printStackTrace();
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

	// .wav 배경음악을 반복 재생
	// Clip은 파일 전체를 메모리에 올려 두고 스스로 반복하므로 별도 스레드가 필요 없음
	private static void loopWav(File file, String fileName) {
		try (AudioInputStream input = AudioSystem.getAudioInputStream(file)) {
			Clip clip = AudioSystem.getClip();
			clip.open(input);  // 소리 데이터를 모두 읽어 둠 (그래서 input은 바로 닫아도 됨)
			clip.loop(Clip.LOOP_CONTINUOUSLY);  // 끝나면 처음부터 계속 반복
			loopClip = clip;
			loopFileName = fileName;
		} catch (IOException | UnsupportedAudioFileException | LineUnavailableException e) {
			e.printStackTrace();
		}
	}

	// 소리 파일을 찾음
	// Eclipse는 YachtDice 폴더에서, 터미널은 저장소 최상위 폴더에서 실행할 수 있으므로 두 경로를 모두 확인
	private static File findFile(String fileName) {
		String[] folders = { "music/", "YachtDice/music/" };
		for (String folder : folders) {
			File file = new File(folder + fileName);
			if (file.exists()) return file;
		}
		System.err.println("소리 파일을 찾을 수 없음: " + fileName);  // 경로 문제를 바로 알 수 있게 출력
		return null;
	}
}
