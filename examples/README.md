# Example adapter

CameraSaveIntegration.java shows an independent persisted switch, a capture snapshot,
and a call on the photo save worker. It is not a self-contained app or a replacement for
a Camera2 capture session. Import it into your own host, connect the actual shutter
timestamp and upright SDR bitmap, and preserve the original bytes until the output is
committed. Read [integration (EN)](../docs/en/INTEGRATION.md) /
[integracja (PL)](../docs/pl/INTEGRACJA.md). The sample Activity demonstrates the visual
controls without using a camera.
