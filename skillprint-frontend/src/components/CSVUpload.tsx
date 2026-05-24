import { useRef, useState } from 'react';

interface CSVUploadProps {
  onUpload: (file: File) => Promise<void>;
}

export default function CSVUpload({ onUpload }: CSVUploadProps) {
  const [dragging, setDragging] = useState(false);
  const fileInput = useRef<HTMLInputElement | null>(null);

  async function handleFile(file: File | undefined) {
    if (!file) return;
    await onUpload(file);
  }

  return (
    <>
      <input
        ref={fileInput}
        className="hidden"
        type="file"
        accept=".csv"
        onChange={(e) => handleFile(e.target.files?.[0])}
      />
      <div
        className={`border-2 border-dashed border-outline-variant ${
          dragging ? 'bg-surface-success-hover' : 'bg-surface'
        } hover:bg-surface-success-hover transition-colors duration-200 rounded-xl p-xl flex flex-col items-center justify-center text-center cursor-pointer group`}
        onClick={() => fileInput.current?.click()}
        onDragOver={(e) => {
          e.preventDefault();
          setDragging(true);
        }}
        onDragLeave={() => setDragging(false)}
        onDrop={async (e) => {
          e.preventDefault();
          setDragging(false);
          await handleFile(e.dataTransfer.files?.[0]);
        }}
      >
        <div className="w-12 h-12 bg-surface-container-high group-hover:bg-primary-container/20 rounded-full flex items-center justify-center mb-md transition-colors">
          <span className="material-symbols-outlined text-[28px] text-primary">upload_file</span>
        </div>
        <p className="font-body-md text-body-md text-on-surface-variant max-w-[280px]">
          <span className="font-label-md text-label-md text-primary">Click to upload</span> or drag and drop student
          scores CSV after the exam is complete.
        </p>
      </div>
    </>
  );
}
