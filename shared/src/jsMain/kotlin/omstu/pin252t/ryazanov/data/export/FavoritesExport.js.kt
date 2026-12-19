package omstu.pin252t.ryazanov.data.export

actual fun saveFavoritesExport(fileName: String, content: String): String? = try {
    js(
        """(() => {
            const blob = new Blob([content], { type: 'application/json' });
            const url = URL.createObjectURL(blob);
            const link = document.createElement('a');
            link.href = url;
            link.download = fileName;
            document.body.appendChild(link);
            link.click();
            link.remove();
            URL.revokeObjectURL(url);
            return fileName;
        })()"""
    ) as String
} catch (_: Throwable) {
    null
}
