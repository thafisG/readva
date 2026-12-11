declare module 'html2canvas' {
  interface Html2CanvasOptions {
    backgroundColor?: string | null;
    scale?: number;
    useCORS?: boolean;
    imageTimeout?: number;
  }

  function html2canvas(
    element: HTMLElement,
    options?: Partial<Html2CanvasOptions>,
  ): Promise<HTMLCanvasElement>;

  export default html2canvas;
}
