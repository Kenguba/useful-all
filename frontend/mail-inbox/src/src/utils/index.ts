import { getPathWithLocale } from '../i18n/utils'

export const hashPassword = async (password: string) => {
    // user crypto to hash password
    const digest = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(password));
    const hashArray = Array.from(new Uint8Array(digest));
    return hashArray.map(byte => byte.toString(16).padStart(2, '0')).join('');
}

export const getRouterPathWithLang = (path: string, lang: string) => {
    const normalizedLang = lang === 'en'
        || lang === 'es'
        || lang === 'pt-BR'
        || lang === 'ja'
        || lang === 'de'
        ? lang
        : 'zh';

    return getPathWithLocale(path, normalizedLang);
}

const RANDOM_NAME_FIRST = [
    'james', 'mary', 'robert', 'patricia', 'john', 'jennifer', 'michael', 'linda',
    'david', 'elizabeth', 'william', 'barbara', 'richard', 'susan', 'joseph', 'jessica',
    'thomas', 'sarah', 'charles', 'karen', 'daniel', 'nancy', 'matthew', 'lisa',
    'anthony', 'betty', 'mark', 'margaret', 'donald', 'sandra', 'steven', 'ashley',
    'paul', 'kimberly', 'andrew', 'emily', 'joshua', 'michelle', 'kevin', 'dorothy',
]

const RANDOM_NAME_LAST = [
    'smith', 'johnson', 'williams', 'brown', 'jones', 'garcia', 'miller', 'davis',
    'rodriguez', 'martinez', 'hernandez', 'lopez', 'gonzalez', 'wilson', 'anderson',
    'thomas', 'taylor', 'moore', 'jackson', 'martin', 'lee', 'perez', 'thompson',
    'white', 'harris', 'sanchez', 'clark', 'ramirez', 'lewis', 'robinson', 'walker',
    'young', 'allen', 'king', 'wright', 'scott', 'torres', 'nguyen', 'hill',
]

// Generate a random address name locally (e.g. "john.smith", "marylee42"),
// replacing the previous remote faker import so it also works offline.
export const generateRandomAddressName = () => {
    const pick = (words: string[]) => words[Math.floor(Math.random() * words.length)]
    const separator = Math.random() < 0.5 ? '.' : ''
    const suffix = Math.random() < 0.4 ? `${Math.floor(Math.random() * 100)}` : ''
    return `${pick(RANDOM_NAME_FIRST)}${separator}${pick(RANDOM_NAME_LAST)}${suffix}`
}

export const utcToLocalDate = (utcDate: string | null | undefined, useUTCDate: boolean) => {
    if (!utcDate) return '';
    const utcDateString = `${utcDate} UTC`;
    if (useUTCDate) {
        return utcDateString;
    }
    try {
        const date = new Date(utcDateString);
        // if invalid date string
        if (isNaN(date.getTime())) return utcDateString;

        return date.toLocaleString();
    } catch (e) {
        console.error(e);
    }
    return utcDateString;
}
