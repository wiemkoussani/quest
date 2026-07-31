import { Injectable } from '@angular/core';
import { SectionType, FormattedContent } from '../../ia-chat/models/FormattedContent';
import mermaid from 'mermaid';

@Injectable({ providedIn: 'root' })
export class HtmlRendererService {

  render(meta: FormattedContent): string {
    if (!meta?.sections?.length) return '';
    return `<div style="font-family:Inter,'Segoe UI',Roboto,Arial,sans-serif;color:#0f172a;font-size:15px;line-height:1.72">
      ${meta.sections.map(s => this.renderSection(s)).join('')}
    </div>`;
  }

  private renderSection(section: SectionType): string {
    switch (section.type) {
      case 'heading_main':
        return `<h3 style="margin:0 0 12px;font-size:22px;font-weight:800;letter-spacing:-0.01em;color:#0b1220">
                  ${this.escape(section.text)}
                </h3>`;

      case 'heading_section':
        return `<h4 style="margin:18px 0 9px;font-size:17px;font-weight:700;color:#1d4ed8">
                  ${this.escape(section.text)}
                </h4>`;

      case 'heading_sub':
        return `<h5 style="margin:12px 0 7px;font-size:15px;font-weight:700;color:#334155">
                  ${this.escape(section.text)}
                </h5>`;

      case 'paragraph':
        return `<p style="margin:0 0 10px;color:#1e293b">
                  ${this.escape(section.text)}
                </p>`;

      case 'keyvalue':
        return `<p style="margin:0 0 8px;color:#1e293b">
                  <strong style="color:#0b1220;font-weight:700">${this.escape(section.label)}:</strong>
                  <span style="color:#0f766e;font-weight:700"> ${this.escape(section.value)}</span>
                </p>`;

      case 'bullets':
        return `<ul style="margin:2px 0 10px;padding-left:20px;color:#1e293b">
                  ${section.items.map((i) => `<li style="margin:0 0 6px">${this.escape(i)}</li>`).join('')}
                </ul>`;
      case 'table':
        return `<table style="width:100%;border-collapse:collapse;margin:10px 0;font-size:13px">
    <thead>
      <tr>
        ${section.headers
          .map(
            (h) =>
              `<th style="text-align:left;padding:8px 10px;background:#1d4ed8;color:#fff;font-weight:700">
            ${this.escape(h)}
          </th>`,
          )
          .join('')}
      </tr>
    </thead>
    <tbody>
      ${section.rows
        .map(
          (row, i) =>
            `<tr style="background:${i % 2 === 0 ? '#f8fafc' : '#fff'}">
          ${row
              .map((cell) => {
                if (cell !== null && typeof cell === 'object' && !Array.isArray(cell)) {
                  const display = Object.entries(cell)
                    .map(([k, v]) => `<span style="display:block"><strong>${this.escape(k)}:</strong> ${this.escape(v)}</span>`)
                    .join('');
                  return `<td style="padding:7px 10px;border-bottom:1px solid #e2e8f0;color:#1e293b;font-weight:600">
        ${display}
      </td>`;
                }
                const display = typeof cell === 'number' && cell > 1e12 ? new Date(cell).toLocaleString() : cell;
                return `<td style="padding:7px 10px;border-bottom:1px solid #e2e8f0;color:#1e293b;font-weight:600">
      ${this.escape(display)}
    </td>`;
              })
              .join('')}
        </tr>`,
        )
        .join('')}
    </tbody>
  </table>`;
      case 'chart':
        const canvasId = 'chart_' + Math.random().toString(36).slice(2, 9);
        setTimeout(() => {
          const ctx = document.getElementById(canvasId) as HTMLCanvasElement;
          if (!ctx) return;
          if ((ctx as any)._chartInstance) (ctx as any)._chartInstance.destroy();
          const palette = ['#1d4ed8', '#0f766e', '#7c3aed', '#dc2626', '#d97706', '#059669'];
          (ctx as any)._chartInstance = new (window as any).Chart(ctx, {
            type: section.chartType ?? 'bar',
            data: {
              labels: section.labels,
              datasets: [
                {
                  label: section.chartTitle ?? 'Values',
                  data: section.values,
                  backgroundColor: section.chartType === 'doughnut' ? palette : palette[0],
                  borderRadius: 5,
                },
              ],
            },
            options: {
              responsive: true,
              plugins: { legend: { display: true } },
              scales:
                section.chartType === 'doughnut'
                  ? {}
                  : {
                      y: { beginAtZero: true, grid: { color: '#e2e8f0' } },
                      x: { grid: { display: false } },
                    },
            },
          });
        }, 100);
        return `<div style="margin:18px 0;background:#f8fafc;border-radius:10px;
            padding:18px;border:1px solid #e2e8f0">
            <h5 style="margin:0 0 12px;font-size:14px;font-weight:700;color:#334155">
              ${this.escape(section.chartTitle ?? '')}
            </h5>
            <canvas id="${canvasId}" style="max-height:260px"></canvas>
          </div>`;

        case 'diagram':
            const diagramId = 'diagram_' + Math.random().toString(36).slice(2, 9);
            setTimeout(() => {
                const node = document.getElementById(diagramId) as HTMLElement;
                if (node) mermaid.run({ nodes: [node] });
            }, 100);
            return `<div style="margin:18px 0;background:#f8fafc;border-radius:10px;
      padding:18px;border:1px solid #e2e8f0">
      <h5 style="margin:0 0 12px;font-size:14px;font-weight:700;color:#334155">
        ${this.escape(section.diagramTitle ?? '')}
      </h5>
      <div class="mermaid" id="${diagramId}">
        ${section.mermaidDefinition ?? ''}
      </div>
    </div>`;

      case 'raw_html':
        return section.html;

      case 'no_results':
        return `<div style="background:#fff7ed;border:1px solid #fed7aa;border-radius:10px;padding:16px 20px;margin:8px 0">
                  <p style="margin:0 0 6px;font-weight:700;color:#c2410c;font-size:15px">🔍 No Results Found</p>
                  <p style="margin:0 0 8px;color:#1e293b">${this.escape(section.explanation)}</p>
                  ${
                    section.suggestion
                      ? `<p style="margin:0;color:#64748b;font-size:13px">💡 <em>${this.escape(
                          section.suggestion,
                        )}</em></p>`
                      : ''
                  }
                </div>`;

      case 'error':
        return `<div style="background:#fef2f2;border:1px solid #fecaca;border-radius:10px;padding:16px 20px;margin:8px 0">
                  <p style="margin:0 0 6px;font-weight:700;color:#dc2626;font-size:15px">⚠️ Something went wrong</p>
                  <p style="margin:0 0 8px;color:#1e293b">${this.escape(section.explanation)}</p>
                  ${
                    section.suggestion
                      ? `<p style="margin:0;color:#64748b;font-size:13px">💡 <em>${this.escape(
                          section.suggestion,
                        )}</em></p>`
                      : ''
                  }
                </div>`;

      default:
        return '';
    }
  }

  private escape(text: any): string {
    if (text === null || text === undefined) return '';
    return String(text)
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;');
  }
}