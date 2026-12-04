package nangorblast.view;

import java.io.File;
import javax.swing.JOptionPane;
import nangorblast.editor.MapEditor;
import nangorblast.editor.TileSymbol;
import nangorblast.exception.InvalidMapException;

public class MapEditorController {
    private final MapEditor editor;
    private final MapEditorView view;
    private TileSymbol selectedSymbol = TileSymbol.DESTRUCTIBLE;

    public MapEditorController(MapEditorView view) {
        this(new MapEditor(), view);
    }

    public MapEditorController(MapEditor editor, MapEditorView view) {
        this.editor = editor;
        this.view = view;
        if (this.view != null) {
            this.view.setController(this);
            this.view.render(this.editor, selectedSymbol);
        }
    }

    public MapEditor getEditor() {
        return editor;
    }

    public TileSymbol getSelectedSymbol() {
        return selectedSymbol;
    }

    public void onSymbolSelected(TileSymbol symbol) {
        if (symbol == null) {
            return;
        }
        this.selectedSymbol = symbol;
        if (view != null) {
            view.setSelectedSymbol(symbol);
        }
    }

    public void onCellClicked(int x, int y) {
        if (x < 0 || y < 0 || x >= editor.getWidth() || y >= editor.getHeight()) {
            return;
        }
        editor.setCell(x, y, selectedSymbol);
        if (view != null) {
            view.render(editor, selectedSymbol);
        }
    }

    public void onValidate() {
        try {
            editor.validate();
            if (view != null) {
                view.showStatus("Map VALID! Siap disimpan ke config/custom/.", false);
            }
        } catch (InvalidMapException e) {
            if (view != null) {
                view.showStatus("Belum valid: " + e.getMessage(), true);
            }
        }
    }

    public void onSave() {
        try {
            editor.validate();
        } catch (InvalidMapException e) {
            if (view != null) {
                view.showStatus("Gagal simpan: " + e.getMessage(), true);
            }
            return;
        }

        String defaultName = "custom_blue_resort.txt";
        String input = JOptionPane.showInputDialog(view, "Masukkan nama file map (.txt) di folder config/custom/:", defaultName);
        if (input == null || input.isBlank()) {
            return;
        }
        String fileName = input.trim();
        if (!fileName.toLowerCase().endsWith(".txt")) {
            fileName = fileName + ".txt";
        }
        File target = new File("config/custom", fileName);

        try {
            editor.save(target.getPath());
            if (view != null) {
                view.showStatus("Berhasil disimpan ke: " + target.getPath(), false);
            }
        } catch (InvalidMapException e) {
            if (view != null) {
                view.showStatus("Gagal simpan: " + e.getMessage(), true);
            }
        }
    }

    public void onLoad() {
        File chosen = CustomMapDialog.chooseMapForEditor(view);
        if (chosen == null) {
            return;
        }
        try {
            editor.load(chosen.getAbsolutePath());
            if (view != null) {
                view.render(editor, selectedSymbol);
                view.showStatus("Map dimuat: " + chosen.getName(), false);
            }
        } catch (InvalidMapException e) {
            if (view != null) {
                view.showStatus("Gagal memuat map: " + e.getMessage(), true);
            }
        }
    }

    public void onReset() {
        editor.newMap();
        if (view != null) {
            view.render(editor, selectedSymbol);
            view.showStatus("Grid di-reset ke pagar Indestructible 14x10.", false);
        }
    }
}
