import { BottomSheet, BottomSheetDialogManager } from 'pure-web-bottom-sheet';

/*
 * Mouse drag support, adapted from the not yet merged pull request
 * https://github.com/viliket/pure-web-bottom-sheet/pull/18 with the same
 * `mouse-drag` attribute: no value drags from header and footer, "header"
 * from the header only and "sheet" from anywhere in the sheet. Touch input
 * scrolls the sheet natively and is not affected.
 *
 * Remove this subclass once the web component supports the attribute.
 */
const mouseDragStyles = `
  :host([mouse-drag]) { scroll-behavior: smooth; }
  :host([mouse-drag]) .sheet { cursor: auto; }
  :host([mouse-drag]) .sheet-header,
  :host([mouse-drag]:not([mouse-drag="header"])) .sheet-footer,
  :host([mouse-drag="sheet"]) .sheet {
    cursor: grab;
    user-select: none;
    -webkit-user-select: none;
  }
  :host([mouse-drag][data-mouse-dragging]) {
    scroll-behavior: auto;
    --snap-point-align: none;
    user-select: none;
    -webkit-user-select: none;
  }
  :host([mouse-drag][data-mouse-dragging]) .snap.initial,
  :host([mouse-drag][data-mouse-dragging]) ::slotted([slot="snap"].initial) {
    --snap-point-align: none;
  }
  :host([mouse-drag][data-mouse-dragging]) .sheet,
  :host([mouse-drag][data-mouse-dragging]) .sheet-header,
  :host([mouse-drag][data-mouse-dragging]) .sheet-footer {
    cursor: grabbing;
  }
`;

const DRAG_THRESHOLD = 10;

/*
 * Focus ring only for keyboard focus, like in Vaadin components. The sheet is
 * focusable (tabindex 0) and the web component draws an outline around the
 * handle on :host(:focus-visible). Safari matches :focus-visible also when
 * showModal() focuses the sheet after a mouse click, so the sheet gets the
 * `focus-ring` attribute only when the latest interaction was the keyboard.
 */
const focusRingStyles = `
  :host(:focus-visible:not([focus-ring])) .handle { outline: none; }
`;

let keyboardActive = false;
document.addEventListener('keydown', () => (keyboardActive = true), true);
document.addEventListener('pointerdown', () => (keyboardActive = false), true);

class VaadinBottomSheet extends BottomSheet {
  static observedAttributes = [...BottomSheet.observedAttributes, 'mouse-drag'];

  #cleanupMouseDrag = null;

  constructor() {
    super();
    const style = document.createElement('style');
    style.textContent = mouseDragStyles + focusRingStyles;
    this.shadowRoot.append(style);
    this.addEventListener('focus', () => this.toggleAttribute('focus-ring', keyboardActive));
    this.addEventListener('blur', () => this.removeAttribute('focus-ring'));
    // Each scrollTop assignment while dragging fires scrollend, which would end
    // the nested scroll mode's scrolling state too early. Capture listeners run
    // before the component's own listener on the same element.
    this.addEventListener(
      'scrollend',
      (e) => {
        if ('mouseDragging' in this.dataset) {
          e.stopImmediatePropagation();
        }
      },
      { capture: true },
    );
  }

  attributeChangedCallback(name, oldValue, newValue) {
    if (name !== 'mouse-drag') {
      super.attributeChangedCallback(name, oldValue, newValue);
      return;
    }
    if (newValue !== null) {
      if (!this.#cleanupMouseDrag) {
        this.#setupMouseDrag();
      }
    } else if (this.#cleanupMouseDrag) {
      this.#cleanupMouseDrag();
    }
  }

  #setupMouseDrag() {
    const sheet = this.shadowRoot.querySelector('.sheet');
    if (!sheet) return;
    const header = this.shadowRoot.querySelector('.sheet-header');
    const footer = this.shadowRoot.querySelector('.sheet-footer');

    let startY = 0;
    let startScrollTop = 0;

    const cleanupDrag = () => {
      document.removeEventListener('pointermove', handlePointerMove);
      document.removeEventListener('pointerup', handlePointerUp);
      delete this.dataset.mouseDragging;
    };

    const handlePointerDown = (e) => {
      if (e.pointerType !== 'mouse' || e.button !== 0) return;
      const dragMode = this.getAttribute('mouse-drag');
      if (dragMode !== 'sheet') {
        const path = e.composedPath();
        const targets = dragMode === 'header' ? [header] : [header, footer];
        if (!targets.some((el) => el && path.includes(el))) return;
      }
      startY = e.pageY;
      startScrollTop = this.scrollTop;
      document.addEventListener('pointermove', handlePointerMove);
      document.addEventListener('pointerup', handlePointerUp);
    };

    const handlePointerMove = (e) => {
      if (e.pointerType !== 'mouse') return;
      if (!(e.buttons & 1)) {
        cleanupDrag();
        return;
      }
      const deltaY = e.pageY - startY;
      if (!('mouseDragging' in this.dataset)) {
        if (Math.abs(deltaY) < DRAG_THRESHOLD) return;
        this.dataset.mouseDragging = '';
        sheet.setPointerCapture(e.pointerId);
      }
      this.scrollTop = startScrollTop - deltaY;
    };

    const handlePointerUp = (e) => {
      if (e.pointerType !== 'mouse' || e.button !== 0) return;
      const shouldSuppressClick = 'mouseDragging' in this.dataset;
      cleanupDrag();
      // Suppress the click that follows a drag, so that e.g. a button in the
      // header is not activated. Pointer capture alone does not do it in WebKit.
      if (shouldSuppressClick) {
        sheet.addEventListener(
          'click',
          (event) => {
            event.stopPropagation();
            event.preventDefault();
          },
          { capture: true, once: true },
        );
      }
    };

    sheet.addEventListener('pointerdown', handlePointerDown);
    sheet.addEventListener('pointercancel', cleanupDrag);

    this.#cleanupMouseDrag = () => {
      sheet.removeEventListener('pointerdown', handlePointerDown);
      sheet.removeEventListener('pointercancel', cleanupDrag);
      cleanupDrag();
      this.#cleanupMouseDrag = null;
    };
  }
}

if (!customElements.get('bottom-sheet')) {
  customElements.define('bottom-sheet', VaadinBottomSheet);
}
if (!customElements.get('bottom-sheet-dialog-manager')) {
  customElements.define('bottom-sheet-dialog-manager', BottomSheetDialogManager);
}

// Swipe-to-dismiss for sheets in popover mode. In dialog mode the
// <bottom-sheet-dialog-manager> does the same for the wrapping <dialog>.
if (!window.__vaadinBottomSheetPopoverDismiss) {
  window.__vaadinBottomSheetPopoverDismiss = true;
  document.addEventListener('snap-position-change', (event) => {
    const sheet = event.target;
    if (
      event.detail?.sheetState === 'collapsed' &&
      sheet instanceof HTMLElement &&
      sheet.localName === 'bottom-sheet' &&
      sheet.hasAttribute('popover') &&
      sheet.hasAttribute('swipe-to-dismiss') &&
      sheet.matches(':popover-open') &&
      // Safari may report "collapsed" while the open transition still runs
      getComputedStyle(sheet).getPropertyValue('translate') === '0px'
    ) {
      sheet.hidePopover();
    }
  });
}
