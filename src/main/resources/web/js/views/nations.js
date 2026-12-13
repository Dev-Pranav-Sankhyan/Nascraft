import { h, mount } from '../dom.js';
import { t, money, num } from '../i18n.js';
import * as api from '../api.js';

export async function render(root) {
  const data = await api.get('/api/nations');
  const nations = data.nations || [];
  const top = Math.max(1, nations[0]?.totalValue || 1);

  mount(root, h('section', { class: 'page nations narrow' },
    h('div', { class: 'lead' },
      h('h1', null, t('nations.title')),
      h('p', { class: 'lead-line' }, t('nations.lead')),
      nations.length > 0 ? h('p', { class: 'muted' },
        `${t('nations.totalValue')}: `, h('strong', null, money(data.totalValue || 0, { compact: true }))) : null),
    nations.length === 0 ? h('p', { class: 'empty' }, t('nations.empty')) :
      h('ol', { class: 'treasury-list' }, nations.map((n, i) => {
        const meta = [
          t('nations.level', { level: n.level }),
          t('nations.members', { count: n.members }),
          t('nations.claims', { count: n.claims }),
        ].join(' · ');

        const itemRows = (n.items || []).map(it => h('tr', null,
          h('td', null, it.id
            ? h('a', { href: `/item/${encodeURIComponent(it.id)}`, 'data-link': true }, it.name)
            : it.name),
          h('td', { class: 'num' }, num(it.amount)),
          h('td', { class: 'num' }, it.id ? money(it.unitPrice) : t('nations.unlisted')),
          h('td', { class: 'num' }, money(it.value, { compact: true }))));

        return h('li', { class: 'treasury-card' },
          h('div', { class: 'treasury-row' },
            h('span', { class: 'rank' }, i + 1),
            h('span', { class: 'nation-dot', style: { background: n.color || '#F1C40F' }, 'aria-hidden': 'true' }),
            h('div', { class: 'treasury-id' },
              h('div', { class: 'treasury-title-line' },
                h('strong', null, n.name),
                n.underRaid ? h('span', { class: 'raid-pill' }, t('nations.underRaid')) : null),
              h('div', { class: 'treasury-meta' }, meta)),
            h('span', { class: 'rank-bar', 'aria-hidden': 'true' },
              h('span', { style: { width: `${Math.max(1, (n.totalValue / top) * 100)}%`, background: n.color || 'var(--accent)' } })),
            h('span', { class: 'rank-value' }, money(n.totalValue, { compact: true }))),
          (n.items || []).length === 0
            ? h('p', { class: 'treasury-empty' }, t('nations.emptyTreasury'))
            : h('details', { class: 'treasury-details' },
                h('summary', null, t('nations.items', { count: n.items.length, total: num(n.totalItems) })),
                h('table', { class: 'treasury-table' },
                  h('thead', null, h('tr', null,
                    h('th', null, t('col.item')),
                    h('th', { class: 'num' }, t('col.amount')),
                    h('th', { class: 'num' }, t('nations.unitPrice')),
                    h('th', { class: 'num' }, t('col.value')))),
                  h('tbody', null, itemRows))));
      }))));
}
