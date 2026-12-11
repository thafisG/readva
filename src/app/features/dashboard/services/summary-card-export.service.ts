import { DOCUMENT } from '@angular/common';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class SummaryCardExportService {
  private readonly document = inject(DOCUMENT);

  async export(elementId: string, filename: string, share = false): Promise<boolean> {
    const element = this.document.getElementById(elementId);
    if (!element) return false;

    const { default: html2canvas } = await import('html2canvas');
    const canvas = await html2canvas(element, {
      backgroundColor: '#fdf8f4',
      scale: 3,
      useCORS: true,
      imageTimeout: 15000,
    });
    const blob = await new Promise<Blob | null>((resolve) => canvas.toBlob(resolve, 'image/png'));
    if (!blob) return false;

    if (
      share &&
      typeof navigator !== 'undefined' &&
      navigator.share &&
      typeof File !== 'undefined'
    ) {
      const file = new File([blob], filename, { type: 'image/png' });
      if (!navigator.canShare || navigator.canShare({ files: [file] })) {
        await navigator.share({ title: 'Minha leitura no Readva', files: [file] });
        return true;
      }
    }

    const url = URL.createObjectURL(blob);
    const link = this.document.createElement('a');
    link.download = filename;
    link.href = url;
    link.click();
    URL.revokeObjectURL(url);
    return true;
  }
}
