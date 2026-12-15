interface Props {
  text?: string;
}

export function Loader({ text }: Props) {
  return (
    <div className="loader" role="status">
      <span className="loader__spinner" />
      {text && <span className="loader__text">{text}</span>}
    </div>
  );
}
