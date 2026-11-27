import React, { useEffect, useState } from 'react';
import { Download, Package, ShieldCheck, X } from 'lucide-react';

interface BuildArtifact {
  id: string;
  label: string;
  filename: string;
  url: string;
  sizeBytes: number;
  sha256: string;
  description: string;
}

interface BuildManifest {
  appName: string;
  packageName: string;
  versionName: string;
  versionCode: number;
  builtAt: string;
  artifacts: BuildArtifact[];
}

function formatSize(bytes: number): string {
  if (bytes < 1024 * 1024) {
    return `${(bytes / 1024).toFixed(1)} KB`;
  }
  return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
}

export const AndroidBuildsSection: React.FC = () => {
  const [manifest, setManifest] = useState<BuildManifest | null>(null);
  const [open, setOpen] = useState(false);

  useEffect(() => {
    fetch('/downloads/build-manifest.json')
      .then((res) => {
        const ct = res.headers.get('content-type') || '';
        if (!res.ok || !ct.includes('application/json')) return null;
        return res.json();
      })
      .then((data: BuildManifest | null) => {
        if (data && Array.isArray(data.artifacts) && data.artifacts.length > 0) {
          setManifest(data);
        }
      })
      .catch(() => undefined);
  }, []);

  if (!manifest) return null;

  return (
    <>
      <button
        type="button"
        onClick={() => setOpen(true)}
        className="w-full min-h-[44px] px-4 py-2.5 rounded-2xl bg-emerald-500/15 hover:bg-emerald-500/25 border border-emerald-400/40 text-emerald-200 text-sm font-semibold flex items-center justify-center gap-2 transition whitespace-nowrap"
      >
        <Package className="w-4 h-4 text-emerald-300" />
        <span>Download Native APK &amp; AAB</span>
      </button>

      {open && (
        <div
          role="dialog"
          aria-modal="true"
          aria-labelledby="android-builds-title"
          className="fixed inset-0 z-50 flex items-center justify-center bg-slate-950/80 backdrop-blur-sm p-4"
        >
          <div className="w-full max-w-md rounded-3xl bg-[#131D35] border border-slate-700/80 p-6 shadow-2xl flex flex-col gap-4">
            <div className="flex items-start justify-between gap-3">
              <div>
                <p className="text-xs font-semibold tracking-wider text-slate-400 uppercase">
                  Kotlin &amp; Jetpack Compose
                </p>
                <h2
                  id="android-builds-title"
                  className="font-display text-xl font-extrabold text-white mt-0.5"
                >
                  Android Build Files
                </h2>
                <p className="text-xs text-slate-400 mt-1 tabular-nums">
                  {manifest.packageName} · v{manifest.versionName}
                </p>
              </div>
              <button
                type="button"
                onClick={() => setOpen(false)}
                aria-label="Close downloads"
                className="min-h-[44px] min-w-[44px] flex items-center justify-center rounded-xl bg-slate-800 hover:bg-slate-700 text-slate-300"
              >
                <X className="w-4 h-4" />
              </button>
            </div>

            <div className="flex flex-col gap-2.5">
              {manifest.artifacts.map((art) => (
                <a
                  key={art.id}
                  href={art.url}
                  download={art.filename}
                  className="flex items-center justify-between gap-3 rounded-2xl bg-[#0B1120] hover:bg-slate-900 border border-slate-800 hover:border-slate-700 p-3.5 transition group"
                >
                  <div className="min-w-0">
                    <div className="flex items-center gap-1.5">
                      <span className="text-sm font-bold text-white truncate">
                        {art.label}
                      </span>
                      {art.id !== 'debug-apk' && (
                        <ShieldCheck className="w-3.5 h-3.5 text-emerald-400 shrink-0" />
                      )}
                    </div>
                    <p className="text-xs text-slate-400 mt-0.5">
                      {art.description}
                    </p>
                    <p className="text-[11px] text-slate-500 mt-1 tabular-nums truncate">
                      {art.filename} · {formatSize(art.sizeBytes)}
                    </p>
                  </div>

                  <span className="min-h-[44px] px-3.5 rounded-xl bg-emerald-500 group-hover:bg-emerald-400 text-slate-950 font-bold text-xs flex items-center gap-1.5 shrink-0">
                    <Download className="w-3.5 h-3.5" />
                    Download
                  </span>
                </a>
              ))}
            </div>
          </div>
        </div>
      )}
    </>
  );
};
