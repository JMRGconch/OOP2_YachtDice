// LbPanel.java
// 리더보드 화면
// 위: "리더보드" 제목, 가운데: 순위표 (01~05, 점수 차가 큰 순서), 오른쪽 아래: 타이틀 화면으로 버튼
// 순위표는 JTable로 만들고, 한 칸에 두 줄(플레이어 1, 2)을 보여 주기 위해 셀 렌더러를 직접 만듦

import java.awt.*;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.*;

public class LbPanel extends JPanel {
	private static final int ROW_HEIGHT = 90;  // 순위 한 줄의 높이 (이름 두 줄이 들어감)
	private static final Color LINE_COLOR = Color.DARK_GRAY;  // 가로 선 색
	private static final float CELL_FONT_SIZE = 22f;

	// 열: 순위, 이름, 점수, 점수 차
	private static final String[] COLUMNS = { "순위", "이름", "점수", "점수 차" };
	private static final double[] COLUMN_RATIOS = { 0.2, 0.27, 0.27, 0.26 };  // 열 너비 비율

	private MainFrame frame;
	private Leaderboard leaderboard;  // 리더보드 기록 (Leaderboard.txt)

	private DefaultTableModel model;  // 표의 데이터
	private JTable table;  // 순위표

	public LbPanel(MainFrame frame, Leaderboard leaderboard) {
		this.frame = frame;
		this.leaderboard = leaderboard;

		setLayout(new BorderLayout(0, 10));
		setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));  // 화면 가장자리 여백

		// 위: 제목
		JLabel titleLabel = new JLabel("리더보드", SwingConstants.CENTER);
		titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 40f));
		add(titleLabel, BorderLayout.NORTH);

		// 가운데: 순위표
		add(tableArea(), BorderLayout.CENTER);

		// 아래: 오른쪽 정렬로 타이틀 화면 버튼
		JButton titleButton = new JButton("타이틀 화면으로");
		titleButton.setFont(titleButton.getFont().deriveFont(Font.BOLD, 18f));
		titleButton.setPreferredSize(new Dimension(200, 45));
		titleButton.setFocusable(false);
		titleButton.addActionListener(e -> frame.change("titlePanel"));
		JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
		bottom.add(titleButton);
		add(bottom, BorderLayout.SOUTH);

		refresh();
	}

	// 리더보드 화면에 들어올 때마다 최신 기록으로 표를 다시 채움 (MainFrame에서 호출)
	// 기록이 5개보다 적어도 01~05 다섯 줄을 모두 보여 주고, 기록이 없는 줄은 비워 둠
	public void refresh() {
		Vector<Leaderboard.Record> records = leaderboard.getRecords();
		model.setRowCount(0);  // 기존 줄을 모두 지움

		for (int i = 0; i < Leaderboard.MAX_RECORDS; i++) {
			Vector<String> row = new Vector<>();
			row.add(String.format("%02d", i + 1));  // 01, 02, ...
			if (i < records.size()) {
				Leaderboard.Record r = records.get(i);
				row.add(r.getName1() + "\n" + r.getName2());  // \n: 셀 렌더러에서 두 줄로 나눔
				row.add(r.getScore1() + "점\n" + r.getScore2() + "점");
				row.add(r.getDiff() + "점 차");
			}
			else {
				row.add("");
				row.add("");
				row.add("");
			}
			model.addRow(row);
		}
	}

	// 순위표 영역
	private JPanel tableArea() {
		// 표 안의 칸을 클릭해도 고칠 수 없게 함
		model = new DefaultTableModel(COLUMNS, 0) {
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};

		table = new JTable(model);
		table.setRowHeight(ROW_HEIGHT);
		table.setShowVerticalLines(false);  // 세로 선 없이 가로 선만
		table.setShowHorizontalLines(true);
		table.setGridColor(LINE_COLOR);
		table.setIntercellSpacing(new Dimension(0, 1));
		table.setRowSelectionAllowed(false);  // 클릭해도 줄이 선택되어 색이 바뀌지 않게 함
		table.setFocusable(false);
		table.setOpaque(false);  // 배경을 패널과 같게 함
		table.setDefaultRenderer(Object.class, new MultiLineRenderer());
		table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);  // 표 너비가 바뀌어도 열 너비 비율 유지

		TableColumnModel columns = table.getColumnModel();
		for (int i = 0; i < COLUMNS.length; i++) {
			columns.getColumn(i).setPreferredWidth((int) (COLUMN_RATIOS[i] * 1000));
		}

		// JTable을 JScrollPane에 넣지 않으면 머리글(열 이름)이 보이지 않음 → 예시처럼 머리글 없는 표
		// 표의 맨 위 가로 선은 JTable이 그리지 않으므로 감싸는 패널의 위쪽 테두리로 그림
		JPanel tableBox = new JPanel(new BorderLayout());
		tableBox.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, LINE_COLOR));
		tableBox.add(table, BorderLayout.CENTER);

		// 표를 위쪽에 붙이고, 양옆에 여백을 줌
		JPanel area = new JPanel(new BorderLayout());
		area.setBorder(BorderFactory.createEmptyBorder(20, 40, 0, 40));
		area.add(tableBox, BorderLayout.NORTH);
		return area;
	}

	// 셀 하나를 그리는 렌더러: 값을 \n으로 나눠 줄마다 JLabel을 세로로 쌓음
	// 순위 열은 가운데 정렬, 나머지 열은 왼쪽 정렬
	private static class MultiLineRenderer implements TableCellRenderer {
		public Component getTableCellRendererComponent(JTable table, Object value,
				boolean isSelected, boolean hasFocus, int row, int column) {
			String[] lines = (value == null) ? new String[] { "" } : value.toString().split("\n");

			JPanel cell = new JPanel(new GridLayout(lines.length, 1));  // 줄 수만큼 세로로 나눔
			cell.setOpaque(false);
			cell.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));  // 셀 안쪽 여백

			int align = (column == 0) ? SwingConstants.CENTER : SwingConstants.LEFT;
			for (String line : lines) {
				JLabel label = new JLabel(line, align);
				label.setFont(table.getFont().deriveFont(Font.PLAIN, CELL_FONT_SIZE));
				label.setForeground(Color.BLACK);
				cell.add(label);
			}
			return cell;
		}
	}
}
